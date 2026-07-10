/**
 * Automatic retry-on-failure support: {@code RetryAnalyzer} implements TestNG's
 * {@code IRetryAnalyzer} to re-run a failed test up to a configured number of
 * times, and {@code RetryAnnotationTransformer} implements
 * {@code IAnnotationTransformer} to attach the analyzer to every {@code @Test}
 * automatically so authors never have to add
 * {@code retryAnalyzer = RetryAnalyzer.class} by hand.
 */
package com.orangehrm.automation.retry;
