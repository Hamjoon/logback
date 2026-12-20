package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock delegate that the SSLConfigurableServerSocket will forward to.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // The SSLConfigurableServerSocket class in Logback has a constructor that accepts the
        // underlying ServerSocket (the delegate). If such a constructor does not exist,
        // reflection can be used to inject the mock, but the constructor is present in the
        // current Logback version.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        // Act: invoke the method under test.
        socket.setNeedClientAuth(true);

        // Assert: verify that the delegate received the exact call with the same argument.
        Mockito.verify(mockDelegate, Mockito.times(1)).setNeedClientAuth(true);
    }
}
