package biz.bidderdesk.postback.web;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.service.AdminAlertService;
import biz.bidderdesk.postback.service.AdminApiAuthService;
import biz.bidderdesk.postback.service.AdminOptionCatalogService;
import biz.bidderdesk.postback.service.ApiClientAdminService;
import biz.bidderdesk.postback.service.ChannelPromotionLinkService;
import biz.bidderdesk.postback.service.InvolveConversionAdminService;
import biz.bidderdesk.postback.web.dto.ApiClientView;
import biz.bidderdesk.postback.web.dto.ChannelPromotionSaveResponse;
import biz.bidderdesk.postback.web.dto.ChannelPromotionView;
import biz.bidderdesk.postback.web.dto.ConversionPageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminApiController {

    private final AdminApiAuthService adminApiAuthService;
    private final AdminOptionCatalogService adminOptionCatalogService;
    private final ApiClientAdminService apiClientAdminService;
    private final ChannelPromotionLinkService channelPromotionLinkService;
    private final InvolveConversionAdminService involveConversionAdminService;
    private final AdminAlertService adminAlertService;

    public AdminApiController(AdminApiAuthService adminApiAuthService,
                              AdminOptionCatalogService adminOptionCatalogService,
                              ApiClientAdminService apiClientAdminService,
                              ChannelPromotionLinkService channelPromotionLinkService,
                              InvolveConversionAdminService involveConversionAdminService,
                              AdminAlertService adminAlertService) {
        this.adminApiAuthService = adminApiAuthService;
        this.adminOptionCatalogService = adminOptionCatalogService;
        this.apiClientAdminService = apiClientAdminService;
        this.channelPromotionLinkService = channelPromotionLinkService;
        this.involveConversionAdminService = involveConversionAdminService;
        this.adminAlertService = adminAlertService;
    }

    @GetMapping("/session")
    public ResponseEntity<?> session(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("authenticated", Boolean.TRUE);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/options")
    public ResponseEntity<?> listOptions(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        return ResponseEntity.ok(adminOptionCatalogService.listOptions());
    }

    @GetMapping("/api-clients")
    public ResponseEntity<?> listApiClients(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        return ResponseEntity.ok(apiClientAdminService.listClients());
    }

    @GetMapping("/api-clients/{id}")
    public ResponseEntity<?> getApiClient(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @PathVariable("id") Long id) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            return ResponseEntity.ok(apiClientAdminService.findClient(id));
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @PostMapping("/api-clients")
    public ResponseEntity<?> createApiClient(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @RequestBody Map<String, String> requestBody) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            String channel = requestBody == null ? null : requestBody.get("channel");
            return ResponseEntity.ok(apiClientAdminService.createClient(channel));
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @PostMapping("/api-clients/{id}/status")
    public ResponseEntity<?> updateApiClientStatus(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> requestBody) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            String status = requestBody == null ? null : requestBody.get("status");
            ApiClientView view = apiClientAdminService.updateStatus(id, status);
            return ResponseEntity.ok(view);
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @GetMapping("/channel-promotion-links")
    public ResponseEntity<?> listChannelPromotionLinks(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        List<ChannelPromotionView> promotions = channelPromotionLinkService.listPromotions();
        return ResponseEntity.ok(promotions);
    }

    @GetMapping("/channel-promotion-links/{channelUser}")
    public ResponseEntity<?> getChannelPromotionLink(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @PathVariable("channelUser") String channelUser) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            return ResponseEntity.ok(channelPromotionLinkService.findByChannelUser(channelUser));
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @PostMapping("/channel-promotion-link")
    public ResponseEntity<?> saveChannelPromotionLink(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @RequestBody ChannelPromotionLinkRecord promotionLinkRecord) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            ChannelPromotionSaveResponse response = channelPromotionLinkService.save(promotionLinkRecord);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @GetMapping("/conversions")
    public ResponseEntity<?> searchConversions(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @RequestParam(value = "conversionId", required = false) String conversionId,
            @RequestParam(value = "orderId", required = false) String orderId,
            @RequestParam(value = "offerName", required = false) String offerName,
            @RequestParam(value = "offerId", required = false) String offerId,
            @RequestParam(value = "channelUser", required = false) String channelUser,
            @RequestParam(value = "involveStatus", required = false) String involveStatus,
            @RequestParam(value = "syncStatus", required = false) String syncStatus,
            @RequestParam(value = "clickMatchStatus", required = false) String clickMatchStatus,
            @RequestParam(value = "syncSkipReason", required = false) String syncSkipReason,
            @RequestParam(value = "syncFailReason", required = false) String syncFailReason,
            @RequestParam(value = "conversionStartDate", required = false) String conversionStartDate,
            @RequestParam(value = "conversionEndDate", required = false) String conversionEndDate,
            @RequestParam(value = "conversionTimeZone", required = false) String conversionTimeZone,
            @RequestParam(value = "pageNumber", required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            ConversionPageResponse response = involveConversionAdminService.search(
                    conversionId, orderId, offerName, offerId, channelUser, involveStatus, syncStatus,
                    clickMatchStatus, syncSkipReason, syncFailReason,
                    conversionStartDate, conversionEndDate, conversionTimeZone, pageNumber, pageSize);
            return ResponseEntity.ok(response);
        } catch (Exception exception) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody("筛选条件不正确"));
        }
    }

    @GetMapping("/conversions/rows/{conversionRowId}")
    public ResponseEntity<?> getConversionRow(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @PathVariable("conversionRowId") Long conversionRowId) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            InvolveConversion involveConversion = involveConversionAdminService.findById(conversionRowId);
            return ResponseEntity.ok(involveConversion);
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @GetMapping("/conversions/{conversionId}")
    public ResponseEntity<?> getConversion(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken,
            @PathVariable("conversionId") String conversionId) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        try {
            InvolveConversion involveConversion = involveConversionAdminService.findByConversionId(conversionId);
            return ResponseEntity.ok(involveConversion);
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.badRequest().body(adminApiAuthService.errorBody(illegalArgumentException.getMessage()));
        }
    }

    @GetMapping("/alerts")
    public ResponseEntity<?> listAlerts(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        ResponseEntity<?> unauthorized = adminApiAuthService.rejectIfUnauthorized(adminAccessToken);
        if (unauthorized != null) {
            return unauthorized;
        }
        return ResponseEntity.ok(adminAlertService.listAlerts());
    }

    @GetMapping("/alerts/promotion-not-configured")
    public ResponseEntity<?> listPromotionNotConfiguredAlerts(
            @RequestHeader(value = "X-Admin-Access-Token", required = false) String adminAccessToken) {
        return listAlerts(adminAccessToken);
    }
}
