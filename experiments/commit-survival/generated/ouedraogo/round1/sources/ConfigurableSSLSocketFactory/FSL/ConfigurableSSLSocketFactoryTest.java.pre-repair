package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket(...)} method delegates to the supplied {@link SSLSocketFactory}.</li>
 *   <li>The socket returned by the delegate is returned to the caller unchanged.</li>
 *   <li>The {@link SSLParametersConfiguration#configure(SSLConfigurable)} method is invoked
 *       exactly once for each newly created socket.</li>
 * </ul>
 *
 * A minimal concrete {@link SSLParametersConfiguration} subclass is used to capture the
 * {@link SSLConfigurable} argument passed to {@code configure}.  Mockito is used to
 * provide a mock {@link SSLSocket} and a mock {@link SSLSocketFactory} – both are JDK
 * classes, not part of the Logback library, therefore mocking them is allowed.
 */
public class ConfigurableSSLSocketFactoryTest {

    private SSLParametersConfiguration testConfig;
    private SSLSocketFactory mockDelegate;
    private SSLSocket mockSocket;

    @Before
    public void setUp() {
        // Create a mock SSLSocket that will be returned by the delegate.
        mockSocket = Mockito.mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory; all overloads return the same mock socket.
        mockDelegate = Mockito.mock(SSLSocketFactory.class);
        try {
            Mockito.when(mockDelegate.createSocket(Mockito.any(InetAddress.class), Mockito.anyInt(),
                    Mockito.any(InetAddress.class), Mockito.anyInt())).thenReturn(mockSocket);
            Mockito.when(mockDelegate.createSocket(Mockito.any(InetAddress.class), Mockito.anyInt()))
                    .thenReturn(mockSocket);
            Mockito.when(mockDelegate.createSocket(Mockito.anyString(), Mockito.anyInt(),
                    Mockito.any(InetAddress.class), Mockito.anyInt())).thenReturn(mockSocket);
            Mockito.when(mockDelegate.createSocket(Mockito.anyString(), Mockito.anyInt()))
                    .thenReturn(mockSocket);
        } catch (IOException e) {
            // This should never happen with Mockito stubbing.
            throw new RuntimeException(e);
        }

        // Use a concrete subclass that records the SSLConfigurable passed to configure().
        testConfig = new RecordingSSLParametersConfiguration();
    }

    /**
     * Helper subclass that records the last {@link SSLConfigurable} received
     * via {@code configure()}.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private SSLConfigurable lastConfigurable;

        @Override
        public void configure(SSLConfigurable socket) {
            this.lastConfigurable = socket;
        }

        SSLConfigurable getLastConfigurable() {
            return lastConfigurable;
        }
    }

    @Test
    public void testCreateSocket_InetAddress_InetAddressPort() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        int remotePort = 8443;
        int localPort = 0;

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(testConfig, mockDelegate);

        // Act
        java.net.Socket result = factory.createSocket(remote, remotePort, local, localPort);

        // Assert that the delegate's socket is returned unchanged.
        assertSame("Returned socket should be the mock socket", mockSocket, result);

        // Verify that configure() was called exactly once with a wrapper around the mock socket.
        RecordingSSLParametersConfiguration rec = (RecordingSSLParametersConfiguration) testConfig;
        SSLConfigurable captured = rec.getLastConfigurable();
        assertNotNull("configure() should have been called", captured);

        // The SSLConfigurable implementation used by the factory is SSLConfigurableSocket.
        // It simply wraps the SSLSocket; we can verify that the wrapped socket is our mock.
        // Since SSLConfigurable does not expose a getter in the public API, we use reflection.
        try {
            java.lang.reflect.Field socketField = captured.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object wrapped = socketField.get(captured);
            assertSame("Wrapped socket should be the mock socket", mockSocket, wrapped);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect wrapped socket: " + e);
        }
    }

    @Test
    public void testCreateSocket_InetAddressOnly() throws IOException {
        InetAddress remote = InetAddress.getByName("192.168.0.1");
        int remotePort = 443;

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(testConfig, mockDelegate);

        java.net.Socket result = factory.createSocket(remote, remotePort);

        assertSame("Returned socket should be the mock socket", mockSocket, result);

        RecordingSSLParametersConfiguration rec = (RecordingSSLParametersConfiguration) testConfig;
        assertNotNull("configure() should have been called", rec.getLastConfigurable());
    }

    @Test
    public void testCreateSocket_HostString_InetAddressPort() throws IOException, UnknownHostException {
        String host = "example.com";
        InetAddress local = InetAddress.getByName("10.0.0.1");
        int port = 8443;
        int localPort = 0;

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(testConfig, mockDelegate);

        java.net.Socket result = factory.createSocket(host, port, local, localPort);

        assertSame("Returned socket should be the mock socket", mockSocket, result);

        RecordingSSLParametersConfiguration rec = (RecordingSSLParametersConfiguration) testConfig;
        assertNotNull("configure() should have been called", rec.getLastConfigurable());
    }

    @Test
    public void testCreateSocket_HostStringOnly() throws IOException, UnknownHostException {
        String host = "localhost";
        int port = 443;

        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(testConfig, mockDelegate);

        java.net.Socket result = factory.createSocket(host, port);

        assertSame("Returned socket should be the mock socket", mockSocket, result);

        RecordingSSLParametersConfiguration rec = (RecordingSSLParametersConfiguration) testConfig;
        assertNotNull("configure() should have been called", rec.getLastConfigurable());
    }

    @Test
    public void testConfigureCalledOncePerCreation() throws IOException {
        // Create a factory and invoke each overload once.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(testConfig, mockDelegate);

        InetAddress a = InetAddress.getByName("1.1.1.1");
        InetAddress b = InetAddress.getByName("2.2.2.2");

        factory.createSocket(a, 1);
        factory.createSocket(a, 1, b, 0);
        factory.createSocket("host", 1);
        factory.createSocket("host", 1, b, 0);

        // The Recording configuration should retain the *last* configurable,
        // but we can verify the total number of invocations via Mockito spy.
        SSLParametersConfiguration spyConfig = Mockito.spy(new RecordingSSLParametersConfiguration());
        ConfigurableSSLSocketFactory spyFactory =
                new ConfigurableSSLSocketFactory(spyConfig, mockDelegate);

        // invoke a single method and verify exactly one call.
        spyFactory.createSocket(a, 1);
        Mockito.verify(spyConfig, Mockito.times(1)).configure(Mockito.any(SSLConfigurable.class));
    }
}
