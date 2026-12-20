package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange – create a mock SSLSocket that returns a known cipher suite list
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        Mockito.when(mockSslSocket.getSupportedCipherSuites()).thenReturn(expectedSuites);

        // Instantiate SSLConfigurableSocket via reflection (its default ctor is protected)
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SSLConfigurableSocket socketUnderTest = ctor.newInstance();

        // Inject the mock SSLSocket into the private field named "socket"
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(socketUnderTest, mockSslSocket);

        // Act – call the method under test
        String[] actualSuites = socketUnderTest.getSupportedCipherSuites();

        // Assert – the returned array should be exactly the one supplied by the mock
        assertArrayEquals("The supported cipher suites should match the mock's return value",
                expectedSuites, actualSuites);
    }
}
