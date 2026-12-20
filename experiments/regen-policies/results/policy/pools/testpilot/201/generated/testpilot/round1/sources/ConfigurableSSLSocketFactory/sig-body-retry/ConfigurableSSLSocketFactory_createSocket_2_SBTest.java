package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import ch.qos.logback.core.net.ssl.SSLParameters;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_2_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the underlying SSLSocket that the delegate will return
        SSLSocket mockedSslSocket = mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockedDelegate = mock(SSLSocketFactory.class);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;
        when(mockedDelegate.createSocket(host, port)).thenReturn(mockedSslSocket);

        // Mock the SSLParameters (the object that performs configuration)
        SSLParameters mockedParameters = mock(SSLParameters.class);

        // Mock the configuration object required by the factory's constructor
        SSLParametersConfiguration mockedConfig = mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that requires a configuration
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockedConfig, mockedDelegate);

        // Inject the mocked SSLParameters into the private field of the factory via reflection
        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockedParameters);

        // ----- Act -----------------------------------------------------------
        Socket resultSocket = factory.createSocket(host, port);

        // ----- Assert --------------------------------------------------------
        // The socket returned by the factory must be the same instance that the
        // delegate produced (after being cast to SSLSocket).
        assertThat(resultSocket, is(sameInstance(mockedSslSocket)));

        // Verify that the SSLParameters.configure method was invoked exactly once
        // with an SSLConfigurableSocket that wraps the socket returned by the delegate.
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockedParameters, times(1)).configure(captor.capture());

        SSLConfigurableSocket capturedWrapper = captor.getValue();
        assertNotNull("The wrapper passed to configure must not be null", capturedWrapper);

        // Using reflection we can check that the wrapper really holds the mocked socket.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object wrappedSocket = socketField.get(capturedWrapper);
        assertThat(wrappedSocket, is(sameInstance(mockedSslSocket)));
    }
}
