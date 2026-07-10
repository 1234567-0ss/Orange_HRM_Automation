package com.orangehrm.automation.retry;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Attaches {@link RetryAnalyzer} to every {@code @Test} method at annotation-processing
 * time, so test authors never write {@code retryAnalyzer = RetryAnalyzer.class} by hand
 * and can't forget to add it to a new test class. Registered once, globally, via
 * {@code testng.xml}'s {@code <listeners>} block (Phase 6).
 */
public class RetryAnnotationTransformer implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryAnalyzer.class);
    }
}
