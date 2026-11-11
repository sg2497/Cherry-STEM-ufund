package com.ufund.api.ufundapi.interceptor;

import java.util.Optional;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
 
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.service.UserService;
 
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Uses a session token from the authorization token from the request header to authenticate requests.
 * Spring Security will call this interceptor before each request is processed.
 * UserInterceptor
 */
@Component
public class UserInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(UserInterceptor.class);
    private final UserService userService;

    public static final String USER = "user";

    public static final String TOKEN = "token";

    public static final String BEARER = "Bearer";

    /**
     * Constructs a UserInterceptor with the given UserService.
     * @param userService | used to find the user with the session token
     */
    public UserInterceptor(UserService userService) {
        this.userService = userService;
    }

    /**   
     * Intercepts the incoming request and runs before the controller.
     * It checks if the desired action is applicable within the role. 
     * Returning false will stop the request entirely.
     * 
     * @param request the incoming HTTP request
     * @param response the HTTP response
     * @param handler the handler representing the controller method
     * @return true if the request should continue, false if it should be stopped
     */
    @Override 
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod method)){
            return true;
        }
        String token = extractToken(request);
        Optional<User> user = userService.getUserForToken(token);
        // If the user is not found, reject the request immediately
        if (user.isEmpty()){
            logger.warn("Rejected unauthenticated request: {} {}", request.getMethod(), request.getRequestURI());
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return false;
        }
        // Check for role requirements if any
        RoleRequired roleRequired = findRequiredRole(method);
        if (roleRequired != null && user.get().getRole() != roleRequired.value()){
            logger.warn("Rejected {} for {} {}", user.get(), request.getMethod(), request.getRequestURI());
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return false;
        }
        // Attach the user and token to the request which will be used in the controller methods
        request.setAttribute(USER, user.get());
        request.setAttribute(TOKEN, token);
        return true;
    }

    /**
     * Reads the token from the Authorization header of the request.
     * @param request the incoming request
     * @return the extracted token, or null if not present or invalid
     */
    private String extractToken(HttpServletRequest request){
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)){
            return null;
        }
        return header.substring(BEARER.length()).trim();
    }

    /**
     * Finds the RoleRequired annotation on the method, then falls back to the class-level annotation if not present.
     * @param method the handler method to inspect role requirements
     * @return the RoleRequired annotation if present, or null if not found
     */
    private RoleRequired findRequiredRole(HandlerMethod method){
        RoleRequired onMethod = method.getMethodAnnotation(RoleRequired.class);
        if(onMethod != null){
            return onMethod;
        }
        return method.getBeanType().getAnnotation(RoleRequired.class);
    }
}
