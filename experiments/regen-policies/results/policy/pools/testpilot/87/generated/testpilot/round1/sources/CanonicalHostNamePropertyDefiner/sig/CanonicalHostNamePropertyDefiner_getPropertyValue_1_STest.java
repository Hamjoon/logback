package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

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
        // It should be equal to the value returned by the underlying utility class.
        String expected = NetworkAddressUtil.getCanonicalHostName();
        assertEquals("CanonicalHostNamePropertyDefiner should delegate to NetworkAddressUtil",
                     expected, actual);
        // The result should look like a host name (simple sanity check).
        assertTrue("Result should contain at least one dot or be 'localhost'",
                   actual.contains(".") || "localhost".equalsIgnoreCase(actual));
    }
}
