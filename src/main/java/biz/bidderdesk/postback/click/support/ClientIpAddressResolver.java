package biz.bidderdesk.postback.click.support;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.InetAddress;

/**
 * 优先从代理头取公网客户端 IP，没有再用直连远端地址。
 */
@Component
public class ClientIpAddressResolver {

    public String resolvePublicClientIpAddress(String forwardedForHeader,
                                               String realIpHeader,
                                               String remoteAddress) {
        String forwardedPublicAddress = firstPublicAddress(forwardedForHeader);
        if (forwardedPublicAddress != null) {
            return forwardedPublicAddress;
        }
        if (isPublicAddress(realIpHeader)) {
            return realIpHeader.trim();
        }
        if (isPublicAddress(remoteAddress)) {
            return remoteAddress.trim();
        }
        return null;
    }

    private String firstPublicAddress(String forwardedForHeader) {
        if (!StringUtils.hasText(forwardedForHeader)) {
            return null;
        }
        String[] candidates = forwardedForHeader.split(",");
        for (String candidate : candidates) {
            if (isPublicAddress(candidate)) {
                return candidate.trim();
            }
        }
        return null;
    }

    boolean isPublicAddress(String address) {
        if (!StringUtils.hasText(address)) {
            return false;
        }
        String trimmedAddress = address.trim();
        if (trimmedAddress.startsWith("[") && trimmedAddress.endsWith("]") && trimmedAddress.length() > 2) {
            trimmedAddress = trimmedAddress.substring(1, trimmedAddress.length() - 1);
        }
        try {
            InetAddress inetAddress = InetAddress.getByName(trimmedAddress);
            if (inetAddress.isAnyLocalAddress()
                    || inetAddress.isLoopbackAddress()
                    || inetAddress.isLinkLocalAddress()
                    || inetAddress.isSiteLocalAddress()
                    || inetAddress.isMulticastAddress()) {
                return false;
            }
            byte[] addressBytes = inetAddress.getAddress();
            if (addressBytes.length == 4) {
                int firstOctet = addressBytes[0] & 0xFF;
                int secondOctet = addressBytes[1] & 0xFF;
                if (firstOctet == 100 && secondOctet >= 64 && secondOctet <= 127) {
                    return false;
                }
            }
            if (addressBytes.length == 16 && (addressBytes[0] & 0xFE) == 0xFC) {
                return false;
            }
            return true;
        } catch (Exception exception) {
            return false;
        }
    }
}
