package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 *
 * The test verifies that the supplied cipher suite array is stored
 * correctly inside the {@code SSLConfigurableSocket} instance.
 * The implementation of {@code SSLConfigurableSocket} keeps the
 * enabled cipher suites in a private field named {@code enabledCipherSuites};
 * we use reflection to read that field and compare it with the value
 * passed to the setter.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange – create a fresh instance of the class under test
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // Define a sample cipher‑suite array
        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        // Act – invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Use reflection to obtain the private field that stores the suites
        Field field = SSLConfigurableSocket.class.getDeclaredField("enabledCipherSuites");
        field.setAccessible(true);
        Object actual = field.get(socket);

        // Assert – the field should contain the same array reference (or an equal copy)
        assertNotNull("The enabledCipherSuites field should not be null after setting.", actual);
        assertTrue("The enabledCipherSuites field should be a String array.", actual instanceof String[]);
        assertArrayEquals("The stored cipher suites should match the supplied array.", expectedSuites,
                (String[]) actual);
    }
}
