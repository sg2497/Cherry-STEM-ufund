package com.ufund.api.ufundapi.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Logs all HTTP requests and HTTP codes of corresponding responses.
 *
 * @author SWEN Faculty
 * @author Cameron Mock
 */
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(LogInterceptor.class);

    /**
     * Intercepts the incoming HTTP request **before** it reaches the controller.
     *
     * <p>This method logs the HTTP method and request URI using the configured logger.
     * It is part of the Spring MVC {@link org.springframework.web.servlet.HandlerInterceptor} interface.</p>
     *
     * @param request  the current HTTP request
     * @param response the current HTTP response
     * @param handler  the wrapper around the chosen controller method that handles the request
     * @return {@code true} to continue processing the request;
     * {@code false} to abort the request and prevent controller execution
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        logger.info("Request: Method = {}, URI = {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    /**
     * Called after the complete request has finished and the response has been generated.
     *
     * <p>This method is part of the Spring MVC {@link org.springframework.web.servlet.HandlerInterceptor} interface.
     * It is typically used for cleanup activities, logging, or handling exceptions after the request has been fully processed.</p>
     *
     * @param request  the current HTTP request
     * @param response the current HTTP response
     * @param handler  the wrapper around the chosen controller method that handles the request
     * @param ex       any exception thrown during request processing, or {@code null} if none
     */
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        logger.info("Response: Status = {}", response.getStatus());
    }

}
