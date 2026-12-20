package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(mockSslSocket);

        // Act & Assert: set wantClientAuth to true
        wrapper.setWantClientAuth(true);
        // verify that the underlying SSLSocket received the call
        Mockito.verify(mockSslSocket).setWantClientAuth(true);
        // verify that the internal state was updated
        Field wantField = SSLConfigurableSocket.class.getDeclaredField("wantClientAuth");
        wantField.setAccessible(true);
        assertTrue("Internal wantClientAuth flag should be true", (Boolean) wantField.get(wrapper));

        // Act & Assert: set wantClientAuth to false
        wrapper.setWantClientAuth(false);
        // verify that the underlying SSLSocket received the call
        Mockito.verify(mockSslSocket).setWantClientAuth(false);
        // verify that the internal state was updated
        assertFalse("Internal wantClientAuth flag should be false", (Boolean) wantField.get(wrapper));
    }
}
