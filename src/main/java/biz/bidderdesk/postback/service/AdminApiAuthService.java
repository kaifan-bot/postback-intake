package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.AdminApiProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminApiAuthService {

    private final AdminApiProperties adminApiProperties;

    public AdminApiAuthService(AdminApiProperties adminApiProperties) {
        this.adminApiProperties = adminApiProperties;
    }

    public ResponseEntity<?> rejectIfUnauthorized(String adminAccessToken) {
        if (!StringUtils.hasText(adminApiProperties.getAccessToken())) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(errorBody("运营接口未配置访问令牌"));
        }
        if (!adminApiProperties.getAccessToken().equals(adminAccessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("运营接口访问令牌无效"));
        }
        return null;
    }

    public Map<String, String> errorBody(String message) {
        Map<String, String> body = new HashMap<String, String>();
        body.put("message", message);
        return body;
    }
}
