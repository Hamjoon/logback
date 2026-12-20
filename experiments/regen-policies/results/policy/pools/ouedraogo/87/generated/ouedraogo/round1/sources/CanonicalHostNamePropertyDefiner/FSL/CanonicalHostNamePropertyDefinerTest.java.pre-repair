package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * The {@link CanonicalHostNamePropertyDefiner#getPropertyValue()} method delegates
     * to {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.  The latter
     * never throws checked exceptions – it catches them internally and returns a
     * fallback value (normally the plain host name).  Therefore the contract of
     * {@code getPropertyValue()} is simply to return a non‑null, non‑empty string
     * that represents the local host.
     *
     * This test verifies three things:
     * <ul>
     *   <li>The returned value is not {@code null}.</li>
     *   <li>The returned value is not the empty string.</li>
     *   <li>Two successive calls return the same value (idempotence).</li>
     * </ul>
     *
     * The test purposefully does **not** assert an exact host name because that
     * would make the test fragile on machines with unusual network configurations.
     */
    @Test
    public void testGetPropertyValue_isNotNullOrEmpty_andConsistent() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // First call – obtain the host name.
        String first = definer.getPropertyValue();
        assertNotNull("Canonical host name must not be null", first);
        assertFalse("Canonical host name must not be empty", first.isEmpty());

        // Second call – should return the same value (no side‑effects).
        String second = definer.getPropertyValue();
        assertEquals("Subsequent calls must return the same host name", first, second);
    }

    /**
     * Compare the value returned by {@code CanonicalHostNamePropertyDefiner}
     * with the value returned by the static utility method
     * {@link NetworkAddressUtil#getCanonicalLocalHostName()}.
     *
     * The static method can throw {@link java.net.UnknownHostException} or
     * {@link java.net.SocketException}.  If it does, the safe variant used by
     * the property definer falls back to a best‑effort value, which is still
     * guaranteed to be non‑null and non‑empty (as verified by the previous test).
     *
     * This test therefore attempts to call the static method; if it succeeds,
     * the two values must be equal.  If it fails, we only assert that the
     * definer's value is still a sensible non‑null string.
     */
    @Test
    public void testGetPropertyValue_matchesStaticUtilityWhenPossible() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String definerValue = definer.getPropertyValue();

        try {
            String staticValue = NetworkAddressUtil.getCanonicalLocalHostName();
            // When the static call succeeds, both values should be identical.
            assertEquals("Definer value should match static utility value", staticValue, definerValue);
        } catch (Exception e) {
            // The static method threw an exception (e.g., UnknownHostException).
            // The safe variant must still have produced a usable string.
            assertNotNull("Definer must still return a non‑null value after exception", definerValue);
            assertFalse("Definer must still return a non‑empty value after exception", definerValue.isEmpty());
        }
    }

    /**
     * Verify that the class correctly inherits from {@link ch.qos.logback.core.PropertyDefinerBase}
     * and implements {@link ch.qos.logback.core.spi.PropertyDefiner}.
     * This is a lightweight reflective sanity check that guards against accidental
     * refactoring that would break the expected type hierarchy.
     */
    @Test
    public void testClassHierarchy() {
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // The definer must be an instance of PropertyDefinerBase.
        assertTrue("Should be instance of PropertyDefinerBase",
                definer instanceof ch.qos.logback.core.PropertyDefinerBase);

        // The definer must also be an instance of the PropertyDefiner interface.
        assertTrue("Should implement PropertyDefiner",
                definer instanceof ch.qos.logback.core.spi.PropertyDefiner);
    }
}
