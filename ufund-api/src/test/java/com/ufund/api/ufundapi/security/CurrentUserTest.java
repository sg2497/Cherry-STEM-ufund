package com.ufund.api.ufundapi.security;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.ufund.api.ufundapi.entity.User;

/**
 * The unit test suite for the CurrentUser annotation.
 * The annotation has no code of its own, so these tests check that it is set up the way
 * Spring Security needs in order to inject the logged-in user into controller parameters.
 */
@Tag("Security-layer")
public class CurrentUserTest {

    @SuppressWarnings("unused")
    private void sampleHandler(@CurrentUser User user, User notAnnotated) {
    }

    @Test
    public void currentUser_isMetaAnnotatedWithAuthenticationPrincipal() {
        assertTrue(CurrentUser.class.isAnnotationPresent(AuthenticationPrincipal.class));
    }

    @Test
    public void currentUser_isKeptAtRuntime() {
        // Spring reads the annotation with reflection while the app is running
        Retention retention = CurrentUser.class.getAnnotation(Retention.class);

        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    @Test
    public void currentUser_onlyTargetsParameters() {
        Target target = CurrentUser.class.getAnnotation(Target.class);

        assertNotNull(target);
        assertArrayEquals(new ElementType[] { ElementType.PARAMETER }, target.value());
    }

    @Test
    public void currentUser_onParameter_isSeenAsAuthenticationPrincipal() throws Exception {
        // Setup
        Method method = CurrentUserTest.class.getDeclaredMethod("sampleHandler", User.class, User.class);
        Parameter annotated = method.getParameters()[0];

        // Analyze: this is the lookup Spring's argument resolver does
        assertTrue(AnnotatedElementUtils.hasAnnotation(annotated, AuthenticationPrincipal.class));
    }

    @Test
    public void currentUser_methodParameter_hasAnnotation() throws Exception {
        // Setup
        Method method = CurrentUserTest.class.getDeclaredMethod("sampleHandler", User.class, User.class);

        // Analyze
        assertTrue(new MethodParameter(method, 0).hasParameterAnnotation(CurrentUser.class));
        assertFalse(new MethodParameter(method, 1).hasParameterAnnotation(CurrentUser.class));
    }

    @Test
    public void authenticationPrincipalDefaults_areUnchanged() {
        // @CurrentUser doesn't override errorOnInvalidType, so a wrong principal type gives null rather than an error
        AuthenticationPrincipal principal = CurrentUser.class.getAnnotation(AuthenticationPrincipal.class);

        assertFalse(principal.errorOnInvalidType());
        assertEquals("", principal.expression());
    }
}
