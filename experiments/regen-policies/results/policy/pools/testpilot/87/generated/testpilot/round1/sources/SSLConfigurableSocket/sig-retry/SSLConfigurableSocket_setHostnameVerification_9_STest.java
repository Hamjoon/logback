package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.SSLSession;
import java.io.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setHostnameVerification(boolean)}.
 * The test verifies that the internal {@code hostnameVerification} flag is
 * correctly updated when the setter is invoked.  The flag is accessed via
 * reflection because the class does not expose a public getter.
 *
 * The original test failed because {@link SSLConfigurableSocket} does not
 * provide a no‑arg constructor – it requires an {@link SSLSocket} instance.
 * This version supplies a minimal stub {@link SSLSocket} implementation that
 * satisfies the abstract methods, allowing the test to focus solely on the
 * hostname‑verification behaviour.
 */
public class SSLConfigurableSocket_setHostnameVerification_9_STest {

    @Test
    public void testSetHostnameVerification() throws Exception {
        // Create a dummy SSLSocket – only the abstract methods need to be
        // implemented for the constructor of SSLConfigurableSocket.
        SSLSocket dummySslSocket = new SSLSocket() {
            @Override public String[] getSupportedCipherSuites() { return new String[0]; }
            @Override public String[] getEnabledCipherSuites() { return new String[0]; }
            @Override public void setEnabledCipherSuites(String[] suites) {}
            @Override public String[] getSupportedProtocols() { return new String[0]; }
            @Override public String[] getEnabledProtocols() { return new String[0]; }
            @Override public void setEnabledProtocols(String[] protocols) {}
            @Override public SSLSession getSession() { return null; }
            @Override public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {}
            @Override public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {}
            @Override public void startHandshake() throws IOException {}
            @Override public void setUseClientMode(boolean mode) {}
            @Override public boolean getUseClientMode() { return false; }
            @Override public void setNeedClientAuth(boolean need) {}
            @Override public boolean getNeedClientAuth() { return false; }
            @Override public void setWantClientAuth(boolean want) {}
            @Override public boolean getWantClientAuth() { return false; }
            @Override public void setEnableSessionCreation(boolean flag) {}
            @Override public boolean getEnableSessionCreation() { return false; }

            // The following methods are concrete in Socket, but we override them
            // to avoid any I/O during the test.
            @Override public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(new byte[0]);
            }
            @Override public OutputStream getOutputStream() throws IOException {
                return new ByteArrayOutputStream();
            }
        };

        // Create an instance of the class under test using the dummy socket.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(dummySslSocket);

        // Obtain the private field that stores the flag.
        Field flagField = SSLConfigurableSocket.class.getDeclaredField("hostnameVerification");
        flagField.setAccessible(true);

        // Verify default value (should be false according to Logback source).
        assertFalse("Default hostnameVerification should be false",
                (Boolean) flagField.get(socket));

        // Set to true and verify.
        socket.setHostnameVerification(true);
        assertTrue("hostnameVerification should be true after setting true",
                (Boolean) flagField.get(socket));

        // Set back to false and verify.
        socket.setHostnameVerification(false);
        assertFalse("hostnameVerification should be false after setting false",
                (Boolean) flagField.get(socket));
    }
}
