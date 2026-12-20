package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_SBTest {

    @Test
    public void testGetPropertyValue() {
        // Arrange: create the definer under test
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act: obtain the property value
        String actual = definer.getPropertyValue();

        // Assert: the value should be equal to what NetworkAddressUtil would return
        String expected = new NetworkAddressUtil(null).safelyGetCanonicalLocalHostName();

        assertEquals("Canonical host name should match NetworkAddressUtil's result", expected, actual);
        assertNotNull("Result should not be null", actual);
        assertFalse("Result should not be empty", actual.isEmpty());
    }
}
