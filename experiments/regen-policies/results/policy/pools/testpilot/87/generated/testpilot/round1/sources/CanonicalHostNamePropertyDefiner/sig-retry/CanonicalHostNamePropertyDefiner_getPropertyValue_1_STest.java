package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Fixed test for {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 *
 * The original test used {@code NetworkAddressUtil.getCanonicalHostName()}, a method
 * that does not exist in the version of Logback bundled with the kata.  The expected
 * value is now obtained directly via {@link InetAddress#getCanonicalHostName()} with a
 * safe fallback to {@code "localhost"} when the lookup fails.
 */
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_STest {

    @Test
    public void testGetPropertyValue() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act
        String actual = definer.getPropertyValue();

        // Assert
        // The method should never return null – even if the host cannot be resolved,
        // Logback's implementation returns a non‑null placeholder.
        assertNotNull("Property value must not be null", actual);

        // Compute the expected canonical host name using the JDK directly.
        String expected;
        try {
            expected = InetAddress.getLocalHost().getCanonicalHostName();
        } catch (Exception e) {
            // If the lookup fails, Logback falls back to "localhost".
            expected = "localhost";
        }

        assertEquals(
                "CanonicalHostNamePropertyDefiner should delegate to the underlying host name resolution",
                expected,
                actual);

        // The result should look like a host name (simple sanity check).
        assertTrue(
                "Result should contain at least one dot or be 'localhost'",
                actual.contains(".") || "localhost".equalsIgnoreCase(actual));
    }
}
