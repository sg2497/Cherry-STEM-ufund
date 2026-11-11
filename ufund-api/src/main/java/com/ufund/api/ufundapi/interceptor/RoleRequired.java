package com.ufund.api.ufundapi.interceptor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
 
import com.ufund.api.ufundapi.entity.Role;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Basically acts as a gateway that marks controllers as only usable
 * by userss with a given role. When applied in {@link UserInterceptor} actions are denied to certain users.
 * Spring Security evaluates the {@link PreAuthorize} expression before invoking the annotated method.
 * So all wrong roles will get a 403 forbidden on request.
 * Endpoints are like a route that a user can go down, and any that don't use this interface just require the user to be logged in.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('{value}')")
public @interface RoleRequired {
    Role value();
}
