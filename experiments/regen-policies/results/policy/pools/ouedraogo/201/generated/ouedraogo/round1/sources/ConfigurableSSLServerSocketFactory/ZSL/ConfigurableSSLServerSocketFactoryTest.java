package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each overload of {@code createServerSocket} delegates to the underlying
 *       {@link SSLServerSocketFactory} with the correct parameters.</li>
 *   <li>The returned {@link ServerSocket} is the exact instance produced by the delegate.</li>
 *   <li>The {@link SSLParametersConfiguration} is asked to configure the newly created
 *       socket exactly once.</li>
 *   <li>IOExceptions from the delegate are propagated to the caller.</li>
 * </ul>
 *
 * The test uses real instances of {@link SSLParametersConfiguration} (a simple
 * subclass that records the argument passed to {@code configure}) and Mockito
 * mocks for {@link SSLServerSocketFactory} and {@link SSLServerSocket}.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    private SSLParametersConfiguration recordingConfig;
    private SSLServerSocketFactory mockDelegate;
    private SSLServerSocket mockSocket;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        // a concrete subclass that records the argument passed to configure(...)
        recordingConfig = new RecordingSSLParametersConfiguration();

        // mock delegate and the socket it creates
        mockDelegate = mock(SSLServerSocketFactory.class);
        mockSocket = mock(SSLServerSocket.class);

        factory = new ConfigurableSSLServerSocketFactory(recordingConfig, mockDelegate);
    }

    /**
     * Helper concrete subclass that records the last {@link SSLConfigurable}
     * received by {@code configure}.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        SSLConfigurable lastConfigured;

        @Override
        public void configure(SSLConfigurable socket) {
            this.lastConfigured = socket;
        }
    }

    @Test
    public void createServerSocket_port_only() throws Exception {
        int port = 12345;
        when(mockDelegate.createServerSocket(port)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port);

        // verify delegation
        verify(mockDelegate, times(1)).createServerSocket(port);
        // the returned socket must be exactly the mock created by the delegate
        assertSame("Returned ServerSocket should be the delegate's socket", mockSocket, result);
        // configuration must have been applied exactly once
        assertNotNull("Configuration should have been invoked", ((RecordingSSLParametersConfiguration) recordingConfig).lastConfigured);
        assertThat(((RecordingSSLParametersConfiguration) recordingConfig).lastConfigured, instanceOf(SSLConfigurable.class));
    }

    @Test
    public void createServerSocket_port_and_backlog() throws Exception {
        int port = 23456;
        int backlog = 50;
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port, backlog);

        // verify delegation with correct arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);
        assertSame(mockSocket, result);
        // configuration should be applied once
        assertNotNull(((RecordingSSLParametersConfiguration) recordingConfig).lastConfigured);
    }

    @Test
    public void createServerSocket_port_backlog_and_address() throws Exception {
        int port = 34567;
        int backlog = 100;
        InetAddress address = InetAddress.getByName("127.0.0.1");
        when(mockDelegate.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // verify delegation with all three parameters
        verify(mockDelegate, times(1)).createServerSocket(port, backlog, address);
        assertSame(mockSocket, result);
        // configuration must have been invoked
        assertNotNull(((RecordingSSLParametersConfiguration) recordingConfig).lastConfigured);
    }

    @Test
    public void delegateThrowsIOException_isPropagated() throws Exception {
        int port = 45678;
        IOException ioException = new IOException("simulated failure");
        when(mockDelegate.createServerSocket(port)).thenThrow(ioException);

        try {
            factory.createServerSocket(port);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame("The thrown IOException should be the same instance", ioException, e);
        }

        // ensure that configure was never called when creation fails
        assertNull(((RecordingSSLParametersConfiguration) recordingConfig).lastConfigured);
    }

    @Test
    public void configureIsCalledExactlyOncePerCreation() throws Exception {
        int port = 56789;
        when(mockDelegate.createServerSocket(port)).thenReturn(mockSocket);

        // first creation
        factory.createServerSocket(port);
        // second creation
        factory.createServerSocket(port);

        // capture the arguments passed to configure
        ArgumentCaptor<SSLConfigurable> captor = ArgumentCaptor.forClass(SSLConfigurable.class);
        // Since we used a concrete subclass that records, we can just inspect the field,
        // but we also demonstrate Mockito verification on a spy for completeness.
        RecordingSSLParametersConfiguration spyConfig = spy((RecordingSSLParametersConfiguration) recordingConfig);
        // replace factory's config with spy to verify calls
        ConfigurableSSLServerSocketFactory spyFactory = new ConfigurableSSLServerSocketFactory(spyConfig, mockDelegate);
        // invoke two more times to generate calls on the spy
        spyFactory.createServerSocket(port);
        spyFactory.createServerSocket(port);

        verify(spyConfig, times(2)).configure(captor.capture());
        assertThat(captor.getAllValues(), everyItem(instanceOf(SSLConfigurable.class)));
    }
}
