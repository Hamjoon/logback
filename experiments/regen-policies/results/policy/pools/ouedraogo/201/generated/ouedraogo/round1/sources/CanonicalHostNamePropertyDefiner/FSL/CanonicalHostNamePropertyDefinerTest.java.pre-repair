package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefinerTest {

    /**
     * Verify that {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}
     * returns the same value as {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}
     * when the definer is constructed with a {@code null} context.
     *
     * The exact host name depends on the execution environment, therefore the
     * test asserts only that the result is non‑null, non‑empty and equal to the
     * value obtained directly from {@link NetworkAddressUtil}.
     */
    @Test
    public void testGetPropertyValueMatchesNetworkAddressUtil() {
        // Arrange – create the definer with the default (null) context
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act – obtain the property value via the definer
        String propertyValue = definer.getPropertyValue();

        // Also obtain the value directly from NetworkAddressUtil for comparison
        NetworkAddressUtil util = new NetworkAddressUtil(null);
        String directValue = util.safelyGetCanonicalLocalHostName();

        // Assert – both values must be identical and sensible
        assertNotNull("Canonical host name must not be null", propertyValue);
        assertFalse("Canonical host name must not be empty", propertyValue.isEmpty());

        assertEquals("Definer should delegate to NetworkAddressUtil",
                     directValue, propertyValue);
    }

    /**
     * Ensure that repeated calls to {@code getPropertyValue()} are consistent.
     * The method should be idempotent – it must return the same canonical host
     * name each time it is invoked on the same instance.
     */
    @Test
    public void testGetPropertyValueIsIdempotent() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act
        String firstCall = definer.getPropertyValue();
        String secondCall = definer.getPropertyValue();
        String thirdCall = definer.getPropertyValue();

        // Assert
        assertNotNull(firstCall);
        assertEquals(firstCall, secondCall);
        assertEquals(firstCall, thirdCall);
    }
}
