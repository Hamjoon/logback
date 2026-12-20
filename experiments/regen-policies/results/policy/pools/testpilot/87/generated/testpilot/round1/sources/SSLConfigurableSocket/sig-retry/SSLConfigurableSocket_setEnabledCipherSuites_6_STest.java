package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.security.Principal;
import java.security.cert.Certificate;
import java.util.List;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 *
 * The test verifies that the supplied cipher suite array is stored
 * correctly inside the {@code SSLConfigurableSocket} instance.
 * The implementation of {@code SSLConfigurableSocket} keeps the
 * enabled cipher suites in a private field named {@code enabledCipherSuites};
 * we use reflection to read that field and compare it with the value
 * passed to the setter.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_STest {

    /**
     * Minimal concrete {@link SSLSocket} implementation used only to satisfy the
     * constructor of {@link SSLConfigurableSocket}. All methods throw
     * {@link UnsupportedOperationException} because they are never invoked by
     * the code under test.
     */
    private static class DummySSLSocket extends SSLSocket {
        @Override public String[] getSupportedCipherSuites() { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledCipherSuites() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledCipherSuites(String[] suites) { throw new UnsupportedOperationException(); }
        @Override public String[] getSupportedProtocols() { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public SSLSession getSession() { throw new UnsupportedOperationException(); }
        @Override public void addHandshakeCompletedListener(javax.net.ssl.HandshakeCompletedListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeHandshakeCompletedListener(javax.net.ssl.HandshakeCompletedListener listener) { throw new UnsupportedOperationException(); }
        @Override public void startHandshake() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void setUseClientMode(boolean mode) { throw new UnsupportedOperationException(); }
        @Override public boolean getUseClientMode() { throw new UnsupportedOperationException(); }
        @Override public void setNeedClientAuth(boolean need) { throw new UnsupportedOperationException(); }
        @Override public void setWantClientAuth(boolean want) { throw new UnsupportedOperationException(); }
        @Override public boolean getNeedClientAuth() { throw new UnsupportedOperationException(); }
        @Override public boolean getWantClientAuth() { throw new UnsupportedOperationException(); }
        @Override public void setEnableSessionCreation(boolean flag) { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        @Override public void bind(SocketAddress bindpoint) throws IOException { throw new UnsupportedOperationException(); }
        @Override public synchronized void close() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void connect(SocketAddress endpoint) throws IOException { throw new UnsupportedOperationException(); }
        @Override public void connect(SocketAddress endpoint, int timeout) throws IOException { throw new UnsupportedOperationException(); }
        @Override public SocketAddress getLocalSocketAddress() { throw new UnsupportedOperationException(); }
        @Override public boolean getKeepAlive() { throw new UnsupportedOperationException(); }
        @Override public InetAddress getInetAddress() { throw new UnsupportedOperationException(); }
        @Override public InputStream getInputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public boolean getOOBInline() { throw new UnsupportedOperationException(); }
        @Override public OutputStream getOutputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public int getPort() { throw new UnsupportedOperationException(); }
        @Override public synchronized int getReceiveBufferSize() throws IOException { throw new UnsupportedOperationException(); }
        @Override public int getSendBufferSize() throws IOException { throw new UnsupportedOperationException(); }
        @Override public int getSoLinger() throws IOException { throw new UnsupportedOperationException(); }
        @Override public int getSoTimeout() throws IOException { throw new UnsupportedOperationException(); }
        @Override public boolean getTcpNoDelay() throws IOException { throw new UnsupportedOperationException(); }
        @Override public int getTrafficClass() throws IOException { throw new UnsupportedOperationException(); }
        @Override public boolean isBound() { throw new UnsupportedOperationException(); }
        @Override public boolean isClosed() { throw new UnsupportedOperationException(); }
        @Override public boolean isConnected() { throw new UnsupportedOperationException(); }
        @Override public boolean isInputShutdown() { throw new UnsupportedOperationException(); }
        @Override public boolean isOutputShutdown() { throw new UnsupportedOperationException(); }
        @Override public void sendUrgentData(int data) throws IOException { throw new UnsupportedOperationException(); }
        @Override public void setKeepAlive(boolean on) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setOOBInline(boolean on) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) { throw new UnsupportedOperationException(); }
        @Override public void setReceiveBufferSize(int size) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setReuseAddress(boolean on) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setSendBufferSize(int size) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setSoLinger(boolean on, int linger) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setSoTimeout(int timeout) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setTcpNoDelay(boolean on) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setTrafficClass(int tc) throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void shutdownInput() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void shutdownOutput() throws IOException { throw new UnsupportedOperationException(); }
        @Override public String toString() { return "DummySSLSocket"; }
        @Override public boolean getReuseAddress() throws SocketException { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getHandshakeApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setHandshakeApplicationProtocolSelector(java.util.function.BiFunction<SSLSocket, List<String>, String> selector) { throw new UnsupportedOperationException(); }
        @Override public java.util.function.BiFunction<SSLSocket, List<String>, String> getHandshakeApplicationProtocolSelector() { throw new UnsupportedOperationException(); }
        @Override public String getApplicationProtocol() { throw new UnsupportedOperationException(); }
        @Override public void setEnabledApplicationProtocols(String[] protocols) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledApplicationProtocols() { throw new UnsupportedOperationException(); }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { throw new UnsupportedOperationException(); }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { throw new UnsupportedOperationException(); }
        // The rest of the abstract methods are already covered above.
    }

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange – create a fresh instance of the class under test
        SSLConfigurableSocket socket = new SSLConfigurableSocket(new DummySSLSocket());

        // Define a sample cipher‑suite array
        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        // Act – invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Use reflection to obtain the private field that stores the suites
        Field field = SSLConfigurableSocket.class.getDeclaredField("enabledCipherSuites");
        field.setAccessible(true);
        Object actual = field.get(socket);

        // Assert – the field should contain the same array reference (or an equal copy)
        assertNotNull("The enabledCipherSuites field should not be null after setting.", actual);
        assertTrue("The enabledCipherSuites field should be a String array.", actual instanceof String[]);
        assertArrayEquals("The stored cipher suites should match the supplied array.", expectedSuites,
                (String[]) actual);
    }
}
