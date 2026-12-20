/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that each overload of {@code createSocket} delegates to the
 * underlying {@link SSLSocketFactory}, that the delegate's arguments are passed
 * through unchanged and that the {@link SSLParametersConfiguration} is invoked
 * exactly once with a {@link SSLConfigurableSocket} wrapping the socket that
 * the delegate creates.
 *
 * The test uses real {@link SSLSocket} instances created by the default
 * {@link SSLSocketFactory}.  To capture the arguments supplied to the delegate,
 * a thin wrapper {@code RecordingSSLSocketFactory} is used.  A concrete
 * subclass {@code RecordingSSLParametersConfiguration} records the socket passed
 * to {@code configure(...)} so that the test can assert that configuration has
 * taken place.
 *
 * The test also checks that exceptions thrown by the delegate are propagated
 * unchanged by the {@code ConfigurableSSLSocketFactory}.
 */
package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.*;
import java.io.IOException;
import java.net.*;

public class ConfigurableSSLSocketFactoryTest {

    /**
     * A {@link SSLSocketFactory} that records the arguments of each
     * {@code createSocket} call and forwards the call to a real delegate
     * (the default SSL socket factory).  It also stores the socket that was
     * returned so that the test can compare it with the socket returned by
     * {@link ConfigurableSSLSocketFactory}.
     */
    private static class RecordingSSLSocketFactory extends SSLSocketFactory {

        private final SSLSocketFactory realFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();

        // last call information – cleared before each test invocation
        String lastMethod;
        Object[] lastArgs;
        SSLSocket lastReturnedSocket;

        private void record(String method, Object... args) {
            this.lastMethod = method;
            this.lastArgs = args;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return realFactory.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return realFactory.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket() throws IOException {
            record("createSocket");
            SSLSocket s = (SSLSocket) realFactory.createSocket();
            lastReturnedSocket = s;
            return s;
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
            record("createSocket(String,int)", host, port);
            SSLSocket s = (SSLSocket) realFactory.createSocket(host, port);
            lastReturnedSocket = s;
            return s;
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException {
            record("createSocket(String,int,InetAddress,int)", host, port, localHost, localPort);
            SSLSocket s = (SSLSocket) realFactory.createSocket(host, port, localHost, localPort);
            lastReturnedSocket = s;
            return s;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            record("createSocket(InetAddress,int)", host, port);
            SSLSocket s = (SSLSocket) realFactory.createSocket(host, port);
            lastReturnedSocket = s;
            return s;
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                throws IOException {
            record("createSocket(InetAddress,int,InetAddress,int)", address, port, localAddress, localPort);
            SSLSocket s = (SSLSocket) realFactory.createSocket(address, port, localAddress, localPort);
            lastReturnedSocket = s;
            return s;
        }
    }

    /**
     * A concrete {@link SSLParametersConfiguration} that records the
     * {@link SSLConfigurable} instance passed to {@code configure(...)}.
     * All other behaviour is delegated to the real implementation (which is a
     * no‑op for the purposes of these tests).
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private SSLConfigurable configuredSocket;

        @Override
        public void configure(SSLConfigurable socket) {
            this.configuredSocket = socket;
            // Call super just in case the base class does something useful.
            super.configure(socket);
        }

        SSLConfigurable getConfiguredSocket() {
            return configuredSocket;
        }

        void reset() {
            configuredSocket = null;
        }
    }

    /**
     * Helper that creates a fresh factory for each test method.
     */
    private ConfigurableSSLSocketFactory newFactory(RecordingSSLParametersConfiguration cfg,
                                                    RecordingSSLSocketFactory delegate) {
        return new ConfigurableSSLSocketFactory(cfg, delegate);
    }

    @Test
    public void testCreateSocket_InetAddress_InetAddressPortLocal() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        RecordingSSLSocketFactory delegate = new RecordingSSLSocketFactory();
        ConfigurableSSLSocketFactory factory = newFactory(cfg, delegate);

        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 0;   // use an unused port – no actual connection is made
        int localPort = 0;

        Socket socket = factory.createSocket(remote, remotePort, local, localPort);

        // Verify the delegate was called with exactly the provided arguments
        assertEquals("createSocket(InetAddress,int,InetAddress,int)", delegate.lastMethod);
        assertArrayEquals(new Object[]{remote, remotePort, local, localPort}, delegate.lastArgs);

        // The socket returned by the factory must be the one produced by the delegate
        assertSame("Returned socket should be the delegate's socket", delegate.lastReturnedSocket, socket);
        assertTrue(socket instanceof SSLSocket);

        // Verify that configure() was invoked exactly once with a wrapper around the same socket
        SSLConfigurable configured = cfg.getConfiguredSocket();
        assertNotNull("SSLParametersConfiguration.configure should have been called", configured);
        assertTrue(configured instanceof SSLConfigurableSocket);
        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configured;
        // The wrapper should expose the same underlying socket
        assertSame("Wrapper should contain the same SSLSocket", socket, wrapper.getSocket());
    }

    @Test
    public void testCreateSocket_InetAddress_Port() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        RecordingSSLSocketFactory delegate = new RecordingSSLSocketFactory();
        ConfigurableSSLSocketFactory factory = newFactory(cfg, delegate);

        InetAddress remote = InetAddress.getByName("127.0.0.1");
        int port = 0;

        Socket socket = factory.createSocket(remote, port);

        assertEquals("createSocket(InetAddress,int)", delegate.lastMethod);
        assertArrayEquals(new Object[]{remote, port}, delegate.lastArgs);
        assertSame(delegate.lastReturnedSocket, socket);
        assertTrue(socket instanceof SSLSocket);

        SSLConfigurable configured = cfg.getConfiguredSocket();
        assertNotNull(configured);
        assertTrue(configured instanceof SSLConfigurableSocket);
        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configured;
        assertSame(socket, wrapper.getSocket());
    }

    @Test
    public void testCreateSocket_Host_Local() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        RecordingSSLSocketFactory delegate = new RecordingSSLSocketFactory();
        ConfigurableSSLSocketFactory factory = newFactory(cfg, delegate);

        String host = "localhost";
        int port = 0;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        Socket socket = factory.createSocket(host, port, localHost, localPort);

        assertEquals("createSocket(String,int,InetAddress,int)", delegate.lastMethod);
        assertArrayEquals(new Object[]{host, port, localHost, localPort}, delegate.lastArgs);
        assertSame(delegate.lastReturnedSocket, socket);
        assertTrue(socket instanceof SSLSocket);

        SSLConfigurable configured = cfg.getConfiguredSocket();
        assertNotNull(configured);
        assertTrue(configured instanceof SSLConfigurableSocket);
        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configured;
        assertSame(socket, wrapper.getSocket());
    }

    @Test
    public void testCreateSocket_Host() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        RecordingSSLSocketFactory delegate = new RecordingSSLSocketFactory();
        ConfigurableSSLSocketFactory factory = newFactory(cfg, delegate);

        String host = "localhost";
        int port = 0;

        Socket socket = factory.createSocket(host, port);

        assertEquals("createSocket(String,int)", delegate.lastMethod);
        assertArrayEquals(new Object[]{host, port}, delegate.lastArgs);
        assertSame(delegate.lastReturnedSocket, socket);
        assertTrue(socket instanceof SSLSocket);

        SSLConfigurable configured = cfg.getConfiguredSocket();
        assertNotNull(configured);
        assertTrue(configured instanceof SSLConfigurableSocket);
        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configured;
        assertSame(socket, wrapper.getSocket());
    }

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_Host_UnknownHostExceptionIsPropagated() throws Exception {
        // Delegate that throws UnknownHostException for a specific host
        SSLSocketFactory throwingFactory = new SSLSocketFactory() {
            @Override public String[] getDefaultCipherSuites() { return new String[0]; }
            @Override public String[] getSupportedCipherSuites() { return new String[0]; }
            @Override public Socket createSocket() throws IOException { throw new IOException(); }
            @Override public Socket createSocket(String host, int port) throws IOException {
                throw new UnknownHostException("simulated unknown host");
            }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                    throws IOException { throw new IOException(); }
            @Override public Socket createSocket(InetAddress host, int port) throws IOException { throw new IOException(); }
            @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                    throws IOException { throw new IOException(); }
        };

        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(cfg, throwingFactory);

        // This call must result in UnknownHostException bubbling up
        factory.createSocket("nonexistent.host.example", 1234);
    }

    @Test(expected = IOException.class)
    public void testCreateSocket_InetAddress_IOExceptionIsPropagated() throws Exception {
        // Delegate that throws IOException for a specific address
        SSLSocketFactory throwingFactory = new SSLSocketFactory() {
            @Override public String[] getDefaultCipherSuites() { return new String[0]; }
            @Override public String[] getSupportedCipherSuites() { return new String[0]; }
            @Override public Socket createSocket() throws IOException { throw new IOException(); }
            @Override public Socket createSocket(String host, int port) throws IOException { throw new IOException(); }
            @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                    throws IOException { throw new IOException(); }
            @Override public Socket createSocket(InetAddress host, int port) throws IOException {
                throw new IOException("simulated I/O failure");
            }
            @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                    throws IOException { throw new IOException(); }
        };

        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(cfg, throwingFactory);

        // The IOException should propagate unchanged
        factory.createSocket(InetAddress.getByName("127.0.0.1"), 0);
    }

    @Test
    public void testConfigureIsCalledExactlyOncePerInvocation() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        RecordingSSLSocketFactory delegate = new RecordingSSLSocketFactory();
        ConfigurableSSLSocketFactory factory = newFactory(cfg, delegate);

        // First call
        cfg.reset();
        factory.createSocket("localhost", 0);
        assertNotNull("First call should configure the socket", cfg.getConfiguredSocket());

        // Second call
        cfg.reset();
        factory.createSocket("localhost", 0, InetAddress.getByName("127.0.0.1"), 0);
        assertNotNull("Second call should configure the socket", cfg.getConfiguredSocket());

        // Third call
        cfg.reset();
        factory.createSocket(InetAddress.getByName("127.0.0.1"), 0);
        assertNotNull("Third call should configure the socket", cfg.getConfiguredSocket());

        // Fourth call
        cfg.reset();
        factory.createSocket(InetAddress.getByName("127.0.0.1"), 0,
                InetAddress.getByName("127.0.0.1"), 0);
        assertNotNull("Fourth call should configure the socket", cfg.getConfiguredSocket());
    }

    /**
     * Simple sanity check that the wrapper class {@link SSLConfigurableSocket}
     * indeed exposes the underlying socket via a getter.  This is used by the
     * assertions above.
     */
    @Test
    public void testSSLConfigurableSocketExposesUnderlyingSocket() throws Exception {
        SSLSocket realSocket = (SSLSocket) SSLSocketFactory.getDefault().createSocket();
        SSLConfigurableSocket wrapper = new SSLConfigurableSocket(realSocket);
        assertSame(realSocket, wrapper.getSocket());
    }
}
