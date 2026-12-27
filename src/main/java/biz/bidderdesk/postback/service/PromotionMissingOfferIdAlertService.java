package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.PromotionMissingOfferIdAlert;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PromotionMissingOfferIdAlertService {

    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;

    public PromotionMissingOfferIdAlertService(ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper) {
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
    }

    public List<PromotionMissingOfferIdAlert> listAlerts() {
        List<ChannelPromotionLinkRecord> records = channelPromotionLinkRecordMapper.findMissingOfferId();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        List<PromotionMissingOfferIdAlert> alerts = new ArrayList<PromotionMissingOfferIdAlert>();
        for (ChannelPromotionLinkRecord record : records) {
            PromotionMissingOfferIdAlert alert = new PromotionMissingOfferIdAlert();
            alert.setChannelUser(record.getChannelUser());
            alert.setStatus(record.getStatus());
            alert.setTrafficType(record.getTrafficType());
            alert.setHint("channel_user=" + record.getChannelUser()
                    + " 的推广记录没有 offer_id。补上 Involve 的 offer_id 后，方便核对这条推广对应哪个 offer。");
            alerts.add(alert);
        }
        return alerts;
    }
}
