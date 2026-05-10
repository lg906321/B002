package com.shortlink.statistics.util;

import eu.bitwalker.useragentutils.Browser;
import eu.bitwalker.useragentutils.DeviceType;
import eu.bitwalker.useragentutils.OperatingSystem;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.Data;

public class UserAgentParser {
    
    @Data
    public static class ParsedUserAgent {
        private String browser;
        private String browserVersion;
        private String os;
        private String deviceType;
    }
    
    public static ParsedUserAgent parse(String userAgentString) {
        ParsedUserAgent result = new ParsedUserAgent();
        
        if (userAgentString == null || userAgentString.isEmpty()) {
            result.setBrowser("Unknown");
            result.setBrowserVersion("Unknown");
            result.setOs("Unknown");
            result.setDeviceType("Unknown");
            return result;
        }
        
        try {
            UserAgent userAgent = UserAgent.parseUserAgentString(userAgentString);
            
            Browser browser = userAgent.getBrowser();
            result.setBrowser(browser != null ? browser.getName() : "Unknown");
            result.setBrowserVersion(userAgent.getBrowserVersion() != null ? 
                    userAgent.getBrowserVersion().getVersion() : "Unknown");
            
            OperatingSystem os = userAgent.getOperatingSystem();
            result.setOs(os != null ? os.getName() : "Unknown");
            
            DeviceType deviceType = os != null ? os.getDeviceType() : DeviceType.UNKNOWN;
            if (deviceType != null) {
                switch (deviceType) {
                    case COMPUTER:
                        result.setDeviceType("Desktop");
                        break;
                    case MOBILE:
                        result.setDeviceType("Mobile");
                        break;
                    case TABLET:
                        result.setDeviceType("Tablet");
                        break;
                    case GAME_CONSOLE:
                        result.setDeviceType("Game Console");
                        break;
                    case DMR:
                        result.setDeviceType("DMR");
                        break;
                    case WEARABLE:
                        result.setDeviceType("Wearable");
                        break;
                    default:
                        result.setDeviceType("Unknown");
                }
            } else {
                result.setDeviceType("Unknown");
            }
            
        } catch (Exception e) {
            result.setBrowser("Unknown");
            result.setBrowserVersion("Unknown");
            result.setOs("Unknown");
            result.setDeviceType("Unknown");
        }
        
        return result;
    }
}
