package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Shein 负数转化只记录，并按订单和商品记下对应正数已被冲正。
 * 冲正只记账，未发出的正数仍按正常下单发送。
 * 其他广告主的负数也不发给 TikTok，但不做对单。
 */
@Service
public class SheinConversionReversalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SheinConversionReversalService.class);

    private final InvolveConversionMapper involveConversionMapper;
    private final SheinOfferResolver sheinOfferResolver;

    public SheinConversionReversalService(InvolveConversionMapper involveConversionMapper,
                                          SheinOfferResolver sheinOfferResolver) {
        this.involveConversionMapper = involveConversionMapper;
        this.sheinOfferResolver = sheinOfferResolver;
    }

    public void applyAfterIngest(InvolveConversion involveConversion, Instant now) {
        if (involveConversion == null || involveConversion.getId() == null) {
            return;
        }
        if (sheinOfferResolver.isNegativeAmount(involveConversion)) {
            skipUnlessAlreadySynced(involveConversion, now, SyncSkipReason.negative_amount);
            if (sheinOfferResolver.isSheinOffer(involveConversion)) {
                reverseMatchingPositive(involveConversion, now);
            }
            return;
        }
        if (!sheinOfferResolver.isSheinOffer(involveConversion)) {
            return;
        }
        if (StringUtils.hasText(involveConversion.getReversedByConversionId())) {
            return;
        }
        InvolveConversion matchingNegative = findMatchingNegative(involveConversion);
        if (matchingNegative != null) {
            markReversed(involveConversion, matchingNegative.getConversionId(), now);
        }
    }

    private void reverseMatchingPositive(InvolveConversion negativeConversion, Instant now) {
        if (!hasOrderAndItem(negativeConversion)) {
            LOGGER.info("shein negative missing order or item conversionId={}",
                    negativeConversion.getConversionId());
            return;
        }
        List<InvolveConversion> positiveCandidates = involveConversionMapper.findPositiveByOrderAndItem(
                negativeConversion.getOrderId().trim(),
                negativeConversion.getAdvertiserSub2().trim(),
                negativeConversion.getConversionId());
        List<InvolveConversion> matchedPositives = choosePositives(positiveCandidates, negativeConversion);
        if (matchedPositives.isEmpty()) {
            LOGGER.info("shein negative unmatched conversionId={} orderId={} advertiserSub2={}",
                    negativeConversion.getConversionId(),
                    negativeConversion.getOrderId(),
                    negativeConversion.getAdvertiserSub2());
            return;
        }
        for (InvolveConversion matchedPositive : matchedPositives) {
            markReversed(matchedPositive, negativeConversion.getConversionId(), now);
        }
    }

    private InvolveConversion findMatchingNegative(InvolveConversion positiveConversion) {
        if (!hasOrderAndItem(positiveConversion)) {
            return null;
        }
        List<InvolveConversion> negativeCandidates = involveConversionMapper.findNegativeByOrderAndItem(
                positiveConversion.getOrderId().trim(),
                positiveConversion.getAdvertiserSub2().trim(),
                positiveConversion.getConversionId());
        if (negativeCandidates == null || negativeCandidates.isEmpty()) {
            return null;
        }
        InvolveConversion amountMatched = chooseNegativeByAmount(negativeCandidates, positiveConversion);
        if (amountMatched != null) {
            return amountMatched;
        }
        return negativeCandidates.get(0);
    }

    private List<InvolveConversion> choosePositives(List<InvolveConversion> positiveCandidates,
                                                    InvolveConversion negativeConversion) {
        List<InvolveConversion> matchedPositives = new ArrayList<InvolveConversion>();
        if (positiveCandidates == null || positiveCandidates.isEmpty()) {
            return matchedPositives;
        }
        for (InvolveConversion positiveCandidate : positiveCandidates) {
            if (amountsMatch(positiveCandidate, negativeConversion)) {
                matchedPositives.add(positiveCandidate);
            }
        }
        if (!matchedPositives.isEmpty()) {
            return matchedPositives;
        }
        String firstConversionId = positiveCandidates.get(0).getConversionId();
        for (InvolveConversion positiveCandidate : positiveCandidates) {
            if (firstConversionId != null && firstConversionId.equals(positiveCandidate.getConversionId())) {
                matchedPositives.add(positiveCandidate);
            }
        }
        if (matchedPositives.isEmpty()) {
            matchedPositives.add(positiveCandidates.get(0));
        }
        return matchedPositives;
    }

    private InvolveConversion chooseNegativeByAmount(List<InvolveConversion> negativeCandidates,
                                                     InvolveConversion positiveConversion) {
        for (InvolveConversion negativeCandidate : negativeCandidates) {
            if (amountsMatch(positiveConversion, negativeCandidate)) {
                return negativeCandidate;
            }
        }
        return null;
    }

    private boolean amountsMatch(InvolveConversion positiveConversion, InvolveConversion negativeConversion) {
        if (positiveConversion.resolveSaleAmount() != null && negativeConversion.resolveSaleAmount() != null) {
            return positiveConversion.resolveSaleAmount().compareTo(negativeConversion.resolveSaleAmount().abs()) == 0;
        }
        if (positiveConversion.resolveCommissionAmount() != null && negativeConversion.resolveCommissionAmount() != null) {
            return positiveConversion.resolveCommissionAmount().compareTo(negativeConversion.resolveCommissionAmount().abs()) == 0;
        }
        return false;
    }

    private void markReversed(InvolveConversion positiveConversion, String negativeConversionId, Instant now) {
        involveConversionMapper.markReversed(
                positiveConversion.getId(), negativeConversionId, now, now);
        positiveConversion.setReversedByConversionId(negativeConversionId);
        positiveConversion.setReversedAt(now);
        LOGGER.info("shein conversion reversed conversionId={} reversedByConversionId={} syncStatus={}",
                positiveConversion.getConversionId(),
                negativeConversionId,
                positiveConversion.getSyncStatus());
    }

    private void skipUnlessAlreadySynced(InvolveConversion involveConversion,
                                         Instant now,
                                         SyncSkipReason syncSkipReason) {
        if (involveConversion.getSyncStatus() == SyncStatus.synced) {
            return;
        }
        involveConversionMapper.updateSyncOutcome(
                involveConversion.getId(), SyncStatus.skipped, SyncErrorCode.not_required, syncSkipReason,
                null, null, null, now);
        involveConversion.setSyncStatus(SyncStatus.skipped);
        involveConversion.setSyncError(SyncErrorCode.not_required);
        involveConversion.setSyncSkipReason(syncSkipReason);
        involveConversion.setSyncFailReason(null);
        involveConversion.setSyncFailDetail(null);
    }

    private boolean hasOrderAndItem(InvolveConversion involveConversion) {
        return StringUtils.hasText(involveConversion.getOrderId())
                && StringUtils.hasText(involveConversion.getAdvertiserSub2());
    }
}
