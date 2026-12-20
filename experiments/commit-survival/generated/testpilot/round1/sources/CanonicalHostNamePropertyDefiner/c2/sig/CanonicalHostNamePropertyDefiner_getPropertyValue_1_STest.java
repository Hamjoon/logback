package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_STest {

    @Test
    public void testGetPropertyValue() {
        // Arrange: create the definer instance
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act: obtain the property value from the definer
        String actual = definer.getPropertyValue();

        // Assert: it should match the value returned by NetworkAddressUtil
        String expected = NetworkAddressUtil.getCanonicalHostName();
        assertEquals("Canonical host name returned by the definer should match NetworkAddressUtil",
                     expected, actual);
    }
}
