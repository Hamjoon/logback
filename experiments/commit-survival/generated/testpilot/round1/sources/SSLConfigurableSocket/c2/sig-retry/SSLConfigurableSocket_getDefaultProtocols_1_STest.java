package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.SSLHandshakeException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketAddress;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.channels.SocketChannel;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    /**
     * A minimal concrete {@link javax.net.ssl.SSLSocket} implementation that
     * returns a predefined set of supported protocols. All other abstract
     * methods are stubbed out because they are not relevant for this test.
     */
    private static class DummySSLSocket extends javax.net.ssl.SSLSocket {

        private final String[] supportedProtocols;

        DummySSLSocket(String[] supportedProtocols) throws IOException {
            this.supportedProtocols = supportedProtocols.clone();
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            // For the purpose of this test the enabled protocols are the same as supported.
            return supportedProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            // No‑op for the dummy implementation.
        }

        // -----------------------------------------------------------------
        // Stub implementations of the remaining abstract methods.
        // -----------------------------------------------------------------
        @Override
        public SSLSession getSession() {
            return null;
        }

        @Override
        public void startHandshake() throws IOException {
            // No‑op.
        }

        @Override
        public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {
            // No‑op.
        }

        @Override
        public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {
            // No‑op.
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return new String[0];
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            // No‑op.
        }

        @Override
        public SSLParameters getSSLParameters() {
            return new SSLParameters();
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            // No‑op.
        }

        @Override
        public String getApplicationProtocol() {
            return null;
        }

        @Override
        public void setApplicationProtocol(String protocol) {
            // No‑op.
        }

        @Override
        public javax.net.ssl.SSLHandshakeException getHandshakeException() {
            return null;
        }

        @Override
        public javax.net.ssl.SSLSession getHandshakeSession() {
            return null;
        }

        // The following methods are inherited from java.net.Socket and are not abstract,
        // but we override a few to avoid unwanted side effects during the test.

        @Override
        public InputStream getInputStream() throws IOException {
            return InputStream.nullInputStream();
        }

        @Override
        public OutputStream getOutputStream() throws IOException {
            return OutputStream.nullOutputStream();
        }

        @Override
        public void close() throws IOException {
            // No‑op.
        }

        @Override
        public void connect(SocketAddress endpoint) throws IOException {
            // No‑op.
        }

        @Override
        public void connect(SocketAddress endpoint, int timeout) throws IOException {
            // No‑op.
        }

        @Override
        public void bind(SocketAddress bindpoint) throws IOException {
            // No‑op.
        }

        @Override
        public InetAddress getInetAddress() {
            return null;
        }

        @Override
        public InetAddress getLocalAddress() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public int getLocalPort() {
            return 0;
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public SocketAddress getLocalSocketAddress() {
            return null;
        }

        @Override
        public SocketChannel getChannel() {
            return null;
        }

        @Override
        public void setSoTimeout(int timeout) throws SocketException {
            // No‑op.
        }

        @Override
        public int getSoTimeout() throws SocketException {
            return 0;
        }

        @Override
        public void setTcpNoDelay(boolean on) throws SocketException {
            // No‑op.
        }

        @Override
        public boolean getTcpNoDelay() throws SocketException {
            return false;
        }

        @Override
        public void setReuseAddress(boolean on) throws SocketException {
            // No‑op.
        }

        @Override
        public boolean getReuseAddress() throws SocketException {
            return false;
        }

        @Override
        public void setKeepAlive(boolean on) throws SocketException {
            // No‑op.
        }

        @Override
        public boolean getKeepAlive() throws SocketException {
            return false;
        }

        @Override
        public void setTrafficClass(int tc) throws SocketException {
            // No‑op.
        }

        @Override
        public int getTrafficClass() throws SocketException {
            return 0;
        }

        @Override
        public void setSendBufferSize(int size) throws SocketException {
            // No‑op.
        }

        @Override
        public int getSendBufferSize() throws SocketException {
            return 0;
        }

        @Override
        public void setReceiveBufferSize(int size) throws SocketException {
            // No‑op.
        }

        @Override
        public int getReceiveBufferSize() throws SocketException {
            return 0;
        }

        @Override
        public void setSoLinger(boolean on, int linger) throws SocketException {
            // No‑op.
        }

        @Override
        public int getSoLinger() throws SocketException {
            return -1;
        }

        @Override
        public void shutdownInput() throws IOException {
            // No‑op.
        }

        @Override
        public void shutdownOutput() throws IOException {
            // No‑op.
        }

        @Override
        public boolean isConnected() {
            return true;
        }

        @Override
        public boolean isBound() {
            return true;
        }

        @Override
        public boolean isClosed() {
            return false;
        }

        @Override
        public boolean isInputShutdown() {
            return false;
        }

        @Override
        public boolean isOutputShutdown() {
            return false;
        }

        @Override
        public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {
            // No‑op.
        }
    }

    @Test
    public void testGetDefaultProtocols() throws IOException {
        // Define a known set of default protocols that the dummy socket will report.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Create a dummy SSLSocket that pretends to support the expected protocols.
        DummySSLSocket dummySocket = new DummySSLSocket(expectedProtocols);

        // Wrap the dummy socket with SSLConfigurableSocket (anonymous concrete subclass).
        SSLConfigurableSocket socket = new SSLConfigurableSocket(dummySocket) {};

        // Retrieve the default protocols via the method under test.
        String[] actualProtocols = socket.getDefaultProtocols();

        // Verify that the returned array matches the one we defined.
        assertArrayEquals(
                "The default protocols returned by getDefaultProtocols() should match the supported protocols of the underlying socket.",
                expectedProtocols,
                actualProtocols);
    }
}
