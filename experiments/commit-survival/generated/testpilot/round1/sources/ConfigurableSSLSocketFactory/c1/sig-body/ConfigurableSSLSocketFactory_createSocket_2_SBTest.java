package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableSSLSocketFactory_createSocket_2_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLParameters used for configuration
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockedSocket = Mockito.mock(SSLSocket.class);

        // Define host and port for the test
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // When the delegate is asked to create a socket, return the mocked socket
        Mockito.when(delegate.createSocket(host, port)).thenReturn(mockedSocket);

        // Create an instance of the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Inject the mocked delegate and parameters via reflection (fields are private)
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // Act ----------------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // Assert -------------------------------------------------------------
        // The returned socket must be the same instance that the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockedSocket, result);

        // Verify that the parameters.configure method was called exactly once
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        // The argument passed to configure must wrap the same underlying socket
        SSLConfigurableSocket passedWrapper = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", passedWrapper);
        // SSLConfigurableSocket provides a getSocket() accessor; verify it matches
        Socket wrapped = passedWrapper.getSocket();
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockedSocket, wrapped);
    }
}
