package com.example.employee.configuration;

import com.example.employee.constant.AppConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TechIdFilter extends OncePerRequestFilter {

    // Only safe characters, so a caller cannot forge log lines
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        String incoming = request.getHeader(AppConstants.CORRELATION_HEADER);
        String id = incoming != null && SAFE_ID.matcher(incoming).matches()
                ? incoming : UUID.randomUUID().toString();
        MDC.put(AppConstants.CORRELATION_KEY, id);
        response.setHeader(AppConstants.CORRELATION_HEADER, id);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(AppConstants.CORRELATION_KEY);
        }
    }
}
