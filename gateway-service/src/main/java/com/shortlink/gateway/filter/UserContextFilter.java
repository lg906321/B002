package com.shortlink.gateway.filter;

import com.shortlink.common.context.UserContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class UserContextFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            String userIdStr = httpRequest.getHeader("X-User-Id");
            String username = httpRequest.getHeader("X-Username");
            
            if (userIdStr != null) {
                UserContext.setUserId(Long.parseLong(userIdStr));
            }
            if (username != null) {
                UserContext.setUsername(username);
            }
            
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
