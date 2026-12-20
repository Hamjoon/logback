package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Verify that {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}
     * never returns {@code null} when no explicit {@link Context} is set.
     */
    @Test
    public void testGetPropertyValueNotNullWithDefaultContext() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // No context is set – the underlying ContextAwareBase will hold {@code null}
        String value = definer.getPropertyValue();
        assertNotNull("Canonical host name should never be null", value);
        // The returned value should be a non‑empty string (an empty host name would be very unusual)
        assertFalse("Canonical host name should not be empty", value.isEmpty());
    }

    /**
     * Verify that calling {@code setContext(null)} does not change the
     * behaviour of {@code getPropertyValue()} – it should still return a
     * non‑null, deterministic string.
     */
    @Test
    public void testGetPropertyValueWithExplicitNullContext() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(null); // explicit null – should be safe
        String value = definer.getPropertyValue();
        assertNotNull("Canonical host name should never be null even after setContext(null)", value);
    }

    /**
     * The property value returned by the definer should be identical to the
     * value obtained directly from {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}
     * when the same {@link Context} (or lack thereof) is used.
     */
    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        // No explicit context – both objects will be constructed with a {@code null} context
        String expected = new NetworkAddressUtil(definer.getContext()).safelyGetCanonicalLocalHostName();
        String actual = definer.getPropertyValue();
        assertEquals("Definer should delegate to NetworkAddressUtil", expected, actual);
    }

    /**
     * Repeated invocations must return the same result – the method does not
     * perform any state‑changing operations.
     */
    @Test
    public void testGetPropertyValueIsIdempotent() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String first = definer.getPropertyValue();
        String second = definer.getPropertyValue();
        assertEquals("Subsequent calls must return the same value", first, second);
    }

    /**
     * When the static utility {@link NetworkAddressUtil#getCanonicalLocalHostName()}
     * succeeds, the definer must return exactly the same string.
     * If the static call throws an exception (unlikely on a sane host), we fall back
     * to the safe variant and only assert non‑nullness.
     */
    @Test
    public void testAgainstStaticCanonicalHostNameIfAvailable() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String definerValue = definer.getPropertyValue();

        try {
            String staticValue = NetworkAddressUtil.getCanonicalLocalHostName();
            assertEquals("Definer value should equal the static canonical host name", staticValue, definerValue);
        } catch (Exception e) {
            // If the static method fails, the safe method should still have produced a non‑null value.
            assertNotNull("Definer must still return a non‑null value when static lookup fails", definerValue);
        }
    }
}
