package biz.bidderdesk.postback.click.web;

import biz.bidderdesk.postback.click.service.TiktokAdClickRedirectService;
import biz.bidderdesk.postback.click.support.ClientIpAddressResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;

@RestController
@RequestMapping("/click/tiktok")
public class TiktokAdClickController {

    private final TiktokAdClickRedirectService tiktokAdClickRedirectService;
    private final ClientIpAddressResolver clientIpAddressResolver;

    public TiktokAdClickController(TiktokAdClickRedirectService tiktokAdClickRedirectService,
                                   ClientIpAddressResolver clientIpAddressResolver) {
        this.tiktokAdClickRedirectService = tiktokAdClickRedirectService;
        this.clientIpAddressResolver = clientIpAddressResolver;
    }

    @GetMapping
    public ResponseEntity<Void> redirectTiktokAdClick(
            @RequestParam(value = "channel_user", required = false) String channelUser,
            @RequestParam(value = "redirect", required = false) String redirectTarget,
            @RequestParam(value = "ttclid", required = false) String tiktokClickId,
            HttpServletRequest httpServletRequest) {
        String clientIpAddress = clientIpAddressResolver.resolvePublicClientIpAddress(
                httpServletRequest.getHeader("X-Forwarded-For"),
                httpServletRequest.getHeader("X-Real-IP"),
                httpServletRequest.getRemoteAddr());
        String redirectLocation = tiktokAdClickRedirectService.buildRedirectLocation(
                channelUser,
                redirectTarget,
                tiktokClickId,
                clientIpAddress,
                httpServletRequest.getHeader("User-Agent"));
        if (redirectLocation == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            URI redirectUri = new URI(redirectLocation);
            return ResponseEntity.status(HttpStatus.FOUND).location(redirectUri).build();
        } catch (Exception exception) {
            return ResponseEntity.badRequest().build();
        }
    }
}
