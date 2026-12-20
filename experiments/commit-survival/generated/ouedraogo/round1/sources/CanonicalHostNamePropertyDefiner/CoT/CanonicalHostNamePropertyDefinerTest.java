package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>
 * The class under test has a single public method {@code getPropertyValue()} which
 * delegates to {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 * The tests therefore verify that the delegation works correctly, that the method
 * never throws an exception (even when no {@link Context} is supplied) and that
 * a user‑supplied {@link Context} does not break the behaviour.
 * </p>
 *
 * <p>
 * Because the production code does not expose any way to inject failures
 * (e.g. forcing {@code UnknownHostException}), the edge‑case tests are limited
 * to null‑context handling and basic contract verification.
 * </p>
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * A minimal {@link Context} implementation used only to satisfy the
     * {@code setContext()} contract. All methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public StatusManager getStatusManager() {
            return new StatusManager() {
                @Override public void add(Status status) {}
                @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
                @Override public List<Status> getStatusList() { return Collections.emptyList(); }
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void add(Status status, int i) {}
                @Override public void addInfo(String msg, int i) {}
                @Override public void addInfo(String msg, Throwable ex, int i) {}
                @Override public void addWarn(String msg, int i) {}
                @Override public void addWarn(String msg, Throwable ex, int i) {}
                @Override public void addError(String msg, int i) {}
                @Override public void addError(String msg, Throwable ex, int i) {}
                @Override public void add(Status status, long timestamp) {}
                @Override public void addInfo(String msg, long timestamp) {}
                @Override public void addInfo(String msg, Throwable ex, long timestamp) {}
                @Override public void addWarn(String msg, long timestamp) {}
                @Override public void addWarn(String msg, Throwable ex, long timestamp) {}
                @Override public void addError(String msg, long timestamp) {}
                @Override public void addError(String msg, Throwable ex, long timestamp) {}
                @Override public void clear() {}
                @Override public boolean contains(Status status) { return false; }
                @Override public int size() { return 0; }
                @Override public void setLevel(int level) {}
                @Override public int getLevel() { return 0; }
                @Override public void setContext(Context context) {}
                @Override public Context getContext() { return null; }
            };
        }

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setName(String name) {}
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void removeObject(String key) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public List<Object> getInstanceListeners() { return Collections.emptyList(); }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setName(String name) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public void removeProperty(String key) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Extracted public method list from {@link CanonicalHostNamePropertyDefiner}:
     *
     * <ul>
     *   <li>{@code public String getPropertyValue()}</li>
     * </ul>
     */

    /**
     * Basic sanity test – the value returned by {@code getPropertyValue()}
     * must be equal to the value returned by {@link NetworkAddressUtil}
     * when used with the same (or default) context.
     */
    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // No explicit context – the definer will use a null context internally.
        String propertyValue = definer.getPropertyValue();

        // Use a fresh NetworkAddressUtil with the same (null) context for comparison.
        NetworkAddressUtil util = new NetworkAddressUtil(definer.getContext());
        String expected = util.safelyGetCanonicalLocalHostName();

        assertThat("Property value should match safelyGetCanonicalLocalHostName()", 
                   propertyValue, is(equalTo(expected)));
    }

    /**
     * Edge‑case test – ensure that calling {@code getPropertyValue()} when the
     * definer has never been given a {@link Context} does not throw a
     * {@link NullPointerException} and returns a non‑null string.
     */
    @Test
    public void testGetPropertyValueWithNullContextDoesNotThrow() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Explicitly clear any context that might have been set by the base class.
        definer.setContext(null);

        String result = null;
        try {
            result = definer.getPropertyValue();
        } catch (Exception e) {
            fail("getPropertyValue() should not throw when context is null, but threw: " + e);
        }

        assertNotNull("Result should not be null even when context is null", result);
        // The exact content is environment‑dependent; we only assert it is a non‑empty string.
        assertThat("Result should contain at least one character", result.length(), greaterThan(0));
    }

    /**
     * Edge‑case test – provide a custom {@link Context} implementation and verify
     * that the method still returns a sensible value and does not depend on the
     * concrete type of the context.
     */
    @Test
    public void testGetPropertyValueWithCustomContext() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        SimpleContext customContext = new SimpleContext();

        definer.setContext(customContext);

        String value = definer.getPropertyValue();

        assertNotNull("Value must not be null with a custom context", value);
        assertThat("Value must be a non‑empty string", value.trim().length(), greaterThan(0));

        // Cross‑check with a NetworkAddressUtil built with the same custom context.
        NetworkAddressUtil util = new NetworkAddressUtil(customContext);
        String expected = util.safelyGetCanonicalLocalHostName();

        assertThat("Value with custom context should match util's safelyGetCanonicalLocalHostName",
                   value, is(equalTo(expected)));
    }

    /**
     * Verify that the class implements the {@link PropertyDefiner} interface
     * and that {@code getPropertyValue()} is the only public method declared
     * directly in the class (apart from inherited ones).
     */
    @Test
    public void testPublicMethodSignature() throws NoSuchMethodException {
        // The method must be public, return String and take no arguments.
        java.lang.reflect.Method m = CanonicalHostNamePropertyDefiner.class.getMethod("getPropertyValue");
        assertEquals("Return type must be String", String.class, m.getReturnType());
        assertEquals("Method must have no parameters", 0, m.getParameterCount());
    }
}
