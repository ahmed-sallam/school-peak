package com.tech_peak.sp.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Auditable {

    String action() default "UNKNOWN";

    String entityType() default "";

    boolean logResult() default true;
}
