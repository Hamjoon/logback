package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 * The test verifies that the call is delegated to the underlying socket.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange – create a mock delegate that records the call
        javax.net.ssl.SSLSocket mockDelegate = Mockito.mock(javax.net.ssl.SSLSocket.class);

        // Create the SSLConfigurableSocket instance (uses the no‑arg constructor)
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // Inject the mock delegate via reflection (the field is named "delegate" in the source)
        Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act – invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert – verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledCipherSuites(expectedSuites);
    }
}
