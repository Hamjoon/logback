package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@code setNeedClientAuth(boolean)} method of {@link SSLConfigurableServerSocket}.
 * The test verifies that the call is delegated to the underlying {@link SSLServerSocket}
 * with the exact boolean value supplied.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock SSLServerSocket and an instance of the
        // class under test that uses this mock as its delegate.
        // ------------------------------------------------------------
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // SSLConfigurableServerSocket does not expose a public constructor that
        // accepts a delegate, so we obtain the (likely) package‑private one via
        // reflection and instantiate it.
        Constructor<SSLConfigurableServerSocket> ctor =
                SSLConfigurableServerSocket.class.getDeclaredConstructor(SSLServerSocket.class);
        ctor.setAccessible(true);
        SSLConfigurableServerSocket socket = ctor.newInstance(mockDelegate);

        // ------------------------------------------------------------
        // Act – invoke the method under test with both true and false.
        // ------------------------------------------------------------
        socket.setNeedClientAuth(true);
        socket.setNeedClientAuth(false);

        // ------------------------------------------------------------
        // Assert – verify that the delegate received the exact calls.
        // ------------------------------------------------------------
        Mockito.verify(mockDelegate).setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }
}
