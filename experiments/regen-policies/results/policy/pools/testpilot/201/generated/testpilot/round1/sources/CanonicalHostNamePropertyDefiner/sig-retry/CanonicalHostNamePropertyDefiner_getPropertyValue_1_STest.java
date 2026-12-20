package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.UnknownHostException;

/**
 * Test for {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 */
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_STest {

    @Test
    public void testGetPropertyValue() throws UnknownHostException {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act
        String actual = definer.getPropertyValue();

        // Assert
        // The expected value is whatever NetworkAddressUtil reports as the local host name.
        String expected = NetworkAddressUtil.getLocalHostName();

        // The property value should never be null under normal circumstances.
        assertNotNull("Canonical host name should not be null", actual);

        // It should match the value returned by NetworkAddressUtil.
        assertThat("Canonical host name should match NetworkAddressUtil result",
                actual, Matchers.equalTo(expected));
    }
}
