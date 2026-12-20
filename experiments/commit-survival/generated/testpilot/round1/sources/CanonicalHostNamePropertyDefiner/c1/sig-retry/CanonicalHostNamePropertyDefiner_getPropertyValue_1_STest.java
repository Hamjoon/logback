package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 */
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_STest {

    @Test
    public void testGetPropertyValue() {
        // -----------------------------------------------------------------
        // 1. Normal path – the static utility returns a host name.
        // -----------------------------------------------------------------
        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class)) {
            String expectedHost = "myhost.example.com";

            // Use a lambda instead of a method reference (compatible with older Java versions)
            mocked.when(() -> NetworkAddressUtil.getCanonicalHostName())
                  .thenReturn(expectedHost);

            CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
            String actual = definer.getPropertyValue();

            assertEquals("The property value should be the host name returned by NetworkAddressUtil",
                         expectedHost, actual);
        }

        // -----------------------------------------------------------------
        // 2. Exceptional path – the static utility throws an exception.
        //    The definer should swallow the exception and return null.
        // -----------------------------------------------------------------
        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class)) {
            RuntimeException simulatedFailure = new RuntimeException("simulated network failure");

            // Again, use a lambda for the static call
            mocked.when(() -> NetworkAddressUtil.getCanonicalHostName())
                  .thenThrow(simulatedFailure);

            CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
            String actual = definer.getPropertyValue();

            assertNull("When NetworkAddressUtil throws, getPropertyValue() should return null", actual);
        }
    }
}
