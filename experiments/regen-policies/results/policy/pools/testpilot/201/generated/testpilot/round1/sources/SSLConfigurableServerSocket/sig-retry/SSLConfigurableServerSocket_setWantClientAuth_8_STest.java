package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests for {@link SSLConfigurableServerSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws IOException {
        // Arrange: create a mock SSLServerSocket that will be wrapped.
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(mockSslServerSocket);

        // Act: enable client authentication.
        wrapper.setWantClientAuth(true);

        // Verify: the underlying SSLServerSocket received the corresponding call.
        Mockito.verify(mockSslServerSocket, Mockito.times(1)).setWantClientAuth(true);
    }
}
