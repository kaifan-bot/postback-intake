package biz.bidderdesk.postback.domain;

import java.time.Instant;

/**
 * Involve 回传转化记录。
 * 公共字段在 {@link ConversionRecord}；这里只保留 Involve 原文槽位和 Shein 冲正记账。
 */
public class InvolveConversion extends ConversionRecord {

    private String affiliateSub1;
    private String affiliateSub2;
    private String affiliateSub3;
    private String affiliateSub4;
    private String advertiserSub1;
    private String advertiserSub2;
    private String advertiserSub3;
    private String advertiserSub4;
    private String advertiserSub5;

    /**
     * 冲掉这条正数转化的 Shein 负数 {@code conversion_id}。没有冲正时为空。
     */
    private String reversedByConversionId;
    private Instant reversedAt;

    public String getAffiliateSub1() {
        return affiliateSub1;
    }

    public void setAffiliateSub1(String affiliateSub1) {
        this.affiliateSub1 = affiliateSub1;
    }

    public String getAffiliateSub2() {
        return affiliateSub2;
    }

    public void setAffiliateSub2(String affiliateSub2) {
        this.affiliateSub2 = affiliateSub2;
    }

    public String getAffiliateSub3() {
        return affiliateSub3;
    }

    public void setAffiliateSub3(String affiliateSub3) {
        this.affiliateSub3 = affiliateSub3;
    }

    public String getAffiliateSub4() {
        return affiliateSub4;
    }

    public void setAffiliateSub4(String affiliateSub4) {
        this.affiliateSub4 = affiliateSub4;
    }

    public String getAdvertiserSub1() {
        return advertiserSub1;
    }

    public void setAdvertiserSub1(String advertiserSub1) {
        this.advertiserSub1 = advertiserSub1;
    }

    public String getAdvertiserSub2() {
        return advertiserSub2;
    }

    public void setAdvertiserSub2(String advertiserSub2) {
        this.advertiserSub2 = advertiserSub2;
    }

    public String getAdvertiserSub3() {
        return advertiserSub3;
    }

    public void setAdvertiserSub3(String advertiserSub3) {
        this.advertiserSub3 = advertiserSub3;
    }

    public String getAdvertiserSub4() {
        return advertiserSub4;
    }

    public void setAdvertiserSub4(String advertiserSub4) {
        this.advertiserSub4 = advertiserSub4;
    }

    public String getAdvertiserSub5() {
        return advertiserSub5;
    }

    public void setAdvertiserSub5(String advertiserSub5) {
        this.advertiserSub5 = advertiserSub5;
    }

    public String getReversedByConversionId() {
        return reversedByConversionId;
    }

    public void setReversedByConversionId(String reversedByConversionId) {
        this.reversedByConversionId = reversedByConversionId;
    }

    public Instant getReversedAt() {
        return reversedAt;
    }

    public void setReversedAt(Instant reversedAt) {
        this.reversedAt = reversedAt;
    }
}
