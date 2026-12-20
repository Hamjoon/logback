package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import javax.net.ssl.SSLSocket;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 *
 * The original test tried to inspect a non‑existent private field
 * {@code wantClientAuth}.  In recent versions of Logback the flag is no longer
 * stored as a field, it is delegated directly to the underlying {@link SSLSocket}.
 * This test therefore verifies the behaviour by checking the state of the mock
 * {@link SSLSocket} instead of using reflection.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(mockSslSocket);

        // The mock needs to remember the value passed to setWantClientAuth()
        // so that a subsequent call to getWantClientAuth() returns the same value.
        AtomicBoolean wantAuthState = new AtomicBoolean(false);

        // Capture the argument of setWantClientAuth(boolean)
        Mockito.doAnswer((Answer<Void>) invocation -> {
            boolean value = invocation.getArgument(0);
            wantAuthState.set(value);
            return null;
        }).when(mockSslSocket).setWantClientAuth(Mockito.anyBoolean());

        // Make getWantClientAuth() return the captured value
        Mockito.when(mockSslSocket.getWantClientAuth())
               .thenAnswer((Answer<Boolean>) invocation -> wantAuthState.get());

        // Act & Assert: set wantClientAuth to true
        wrapper.setWantClientAuth(true);
        // verify that the underlying SSLSocket received the call
        Mockito.verify(mockSslSocket).setWantClientAuth(true);
        // verify that the socket now reports wantClientAuth == true
        assertTrue("Underlying SSLSocket should report wantClientAuth = true",
                mockSslSocket.getWantClientAuth());

        // Act & Assert: set wantClientAuth to false
        wrapper.setWantClientAuth(false);
        // verify that the underlying SSLSocket received the call
        Mockito.verify(mockSslSocket).setWantClientAuth(false);
        // verify that the socket now reports wantClientAuth == false
        assertFalse("Underlying SSLSocket should report wantClientAuth = false",
                mockSslSocket.getWantClientAuth());
    }
}
