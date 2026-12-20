package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Expert 1 – Typical use case.
     *
     * The {@link CanonicalHostNamePropertyDefiner#getPropertyValue()} method should return the
     * same value that the static helper {@link NetworkAddressUtil#getCanonicalLocalHostName()}
     * returns.  This validates that the definer correctly delegates to {@link NetworkAddressUtil}
     * and that the context handling does not interfere with the result.
     */
    @Test
    public void testGetPropertyValueReturnsCanonicalHostName() throws Exception {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // No explicit context is set – the default (null) is acceptable for the util class.
        String expected = NetworkAddressUtil.getCanonicalLocalHostName();
        String actual   = definer.getPropertyValue();

        assertNotNull("Canonical host name must not be null", actual);
        assertEquals("Definer should return the same canonical host name as the util class",
                expected, actual);
    }

    /**
     * Expert 2 – Edge case: the definer is used without a Context.
     *
     * {@link NetworkAddressUtil} accepts a {@code null} context (its constructor forwards the
     * argument to {@link ch.qos.logback.core.spi.ContextAwareBase} which tolerates a null value).
     * This test ensures that calling {@code getPropertyValue()} does not throw a
     * {@link NullPointerException} when the context has never been set.
     */
    @Test
    public void testGetPropertyValueWithNullContextDoesNotThrow() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Explicitly clear the context to be sure we are testing the null‑context path.
        definer.setContext(null);

        try {
            String value = definer.getPropertyValue();
            assertNotNull("Even with a null context the property value should be non‑null", value);
        } catch (Exception e) {
            fail("Calling getPropertyValue() with a null context must not throw, but got: " + e);
        }
    }

    /**
     * Expert 3 – Re‑entrancy / consistency.
     *
     * Re‑invoking {@code getPropertyValue()} should yield the same result each time because the
     * underlying host name does not change during the lifetime of the JVM (barring external
     * network re‑configuration, which is outside the scope of a unit test).  This also checks that
     * the method does not unintentionally cache a stale value or mutate internal state.
     */
    @Test
    public void testMultipleCallsReturnConsistentResult() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        String firstCall  = definer.getPropertyValue();
        String secondCall = definer.getPropertyValue();
        String thirdCall  = definer.getPropertyValue();

        assertThat("All calls must return a non‑null value", firstCall, notNullValue());
        assertEquals("Second call must match first call", firstCall, secondCall);
        assertEquals("Third call must match first call", firstCall, thirdCall);
    }
}
