package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock SSLSocket and pass it to the SSLConfigurableSocket constructor.
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Act: invoke the method under test.
        configurableSocket.setNeedClientAuth(true);

        // Assert: the call must be delegated to the underlying SSLSocket.
        Mockito.verify(mockSslSocket, Mockito.times(1)).setNeedClientAuth(true);

        // Additionally, verify that the internal flag has been updated.
        Field needClientAuthField = SSLConfigurableSocket.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);
        boolean needClientAuth = (Boolean) needClientAuthField.get(configurableSocket);
        assertTrue("needClientAuth flag should be true after setNeedClientAuth(true)", needClientAuth);
    }
}
