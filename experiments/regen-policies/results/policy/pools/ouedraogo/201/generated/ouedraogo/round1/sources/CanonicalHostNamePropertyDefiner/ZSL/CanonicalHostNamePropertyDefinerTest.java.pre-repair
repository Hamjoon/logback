package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link CanonicalHostNamePropertyDefiner}.
 *
 * <p>The class under test only overrides {@link #getPropertyValue()} and delegates the
 * actual work to {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.  The tests
 * therefore verify that:
 *
 * <ul>
 *   <li>The returned value is equal to the value obtained directly from {@link NetworkAddressUtil}
 *       using the same (null) context.</li>
 *   <li>The method can be called repeatedly without changing the result.</li>
 *   <li>The class correctly inherits from {@link PropertyDefinerBase} and implements {@link PropertyDefiner}.</li>
 *   <li>Calling {@code getPropertyValue()} does not throw any unexpected exception.</li>
 * </ul>
 *
 * <p>Because the library does not expose a concrete {@link Context} implementation in the
 * public API, the tests use the default (null) context that {@link ContextAwareBase} provides.
 * This mirrors the typical usage of the definer inside Logback where the context is injected
 * by the framework.  The behaviour of {@link NetworkAddressUtil} with a {@code null} context
 * is verified by the library itself and is therefore safe to rely on in the test suite.
 */
public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private CanonicalHostNamePropertyDefiner createDefiner() {
        // The default constructor of PropertyDefinerBase (via ContextAwareBase) does not require any arguments.
        return new CanonicalHostNamePropertyDefiner();
    }

    /**
     * Verify that the class extends {@link PropertyDefinerBase} and implements {@link PropertyDefiner}.
     */
    @Test
    public void testInheritanceAndInterface() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        // The definer must be an instance of PropertyDefinerBase
        assertTrue("Should be instance of PropertyDefinerBase", definer instanceof PropertyDefinerBase);

        // The definer must also implement PropertyDefiner
        assertTrue("Should implement PropertyDefiner", definer instanceof PropertyDefiner);
    }

    /**
     * The primary contract: {@code getPropertyValue()} must return the same value that
     * {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()} returns when constructed
     * with the same context (which is {@code null} by default).
     */
    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        // Obtain the value via the definer
        String definerValue = definer.getPropertyValue();

        // Obtain the expected value directly from NetworkAddressUtil using the same (null) context.
        NetworkAddressUtil directUtil = new NetworkAddressUtil(definer.getContext());
        String expectedValue = directUtil.safelyGetCanonicalLocalHostName();

        // Both strings should be non‑null and equal.
        assertNotNull("Definer returned null", definerValue);
        assertNotNull("Direct NetworkAddressUtil returned null", expectedValue);
        assertEquals("Definer value should match direct util value", expectedValue, definerValue);
    }

    /**
     * Re‑invoking {@code getPropertyValue()} must be idempotent – it should return the same
     * result each time and must not throw an exception.
     */
    @Test
    public void testGetPropertyValueIdempotent() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        String firstCall = definer.getPropertyValue();
        String secondCall = definer.getPropertyValue();
        String thirdCall = definer.getPropertyValue();

        assertNotNull("First call returned null", firstCall);
        assertEquals("Second call should return the same value as first", firstCall, secondCall);
        assertEquals("Third call should return the same value as first", firstCall, thirdCall);
    }

    /**
     * Verify that calling {@code getPropertyValue()} does not propagate any checked exception.
     * The underlying {@link NetworkAddressUtil} methods declare {@code UnknownHostException}
     * and {@code SocketException}, but the “safely” variants swallow those and return a
     * fallback string.  This test ensures that the definer also follows that contract.
     */
    @Test
    public void testGetPropertyValueDoesNotThrowCheckedExceptions() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();

        try {
            String value = definer.getPropertyValue();
            assertNotNull("Returned value should not be null", value);
        } catch (Exception e) {
            fail("getPropertyValue() should not throw any exception, but threw: " + e);
        }
    }

    /**
     * The {@code booleanAsStr} utility method is inherited from {@link PropertyDefinerBase}.
     * Although not part of the overridden behaviour, testing it here provides a tiny
     * verification that the static helper works as expected.
     */
    @Test
    public void testBooleanAsStrUtility() {
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }

    /**
     * Ensure that the definer correctly reports its context (which is {@code null}
     * when not explicitly set).  This is a simple sanity check for the inherited
     * {@code getContext()} method.
     */
    @Test
    public void testContextIsNullByDefault() {
        CanonicalHostNamePropertyDefiner definer = createDefiner();
        assertNull("Context should be null before any explicit set", definer.getContext());
    }

    /**
     * Simulate a typical usage pattern where a user supplies a concrete Context.
     * Because the library does not expose a concrete implementation, we create a minimal
     * stub that satisfies the {@link Context} interface contract.  The stub does not
     * participate in any real logging; it merely allows us to set a non‑null context
     * and verify that the definer forwards it to {@link NetworkAddressUtil}.
     */
    @Test
    public void testWithCustomContext() {
        // Minimal stub implementation of the Context interface.
        class SimpleContext implements Context {
            @Override public String getName() { return "SimpleContext"; }
            @Override public void setName(String name) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
        }

        SimpleContext customContext = new SimpleContext();

        CanonicalHostNamePropertyDefiner definer = createDefiner();
        definer.setContext(customContext);

        // Verify that the context was stored.
        assertSame("Context should be the one we set", customContext, definer.getContext());

        // The value returned should still match the util when built with the same context.
        String definerValue = definer.getPropertyValue();
        NetworkAddressUtil utilWithCustomContext = new NetworkAddressUtil(customContext);
        String expected = utilWithCustomContext.safelyGetCanonicalLocalHostName();

        assertEquals("Value with custom context should match direct util call", expected, definerValue);
    }
}
