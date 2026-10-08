package com.ufund.api.ufundapi.interceptor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
 
import com.ufund.api.ufundapi.entity.Role;

/**
 * Basically acts as a gateway that marks controllers as only usable
 * by userss with a given role. When applied in {@link UserInterceptor} actions are denied to certain users.
 * 
 * Endpoints are like a route that a user can go down, and any that don't use this interface just require the user to be logged in.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleRequired {
    Role value();
}
