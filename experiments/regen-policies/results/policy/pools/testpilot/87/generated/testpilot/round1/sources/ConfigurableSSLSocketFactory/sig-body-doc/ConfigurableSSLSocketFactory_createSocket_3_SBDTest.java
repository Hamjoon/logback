package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_3_SBDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegateMock = mock(SSLSocketFactory.class);
        // Mock the socket that the delegate will return
        SSLSocket socketMock = mock(SSLSocket.class);

        // Define the arguments for the call
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 12345;

        // Stub the delegate to return our mocked socket
        when(delegateMock.createSocket(host, port, localHost, localPort)).thenReturn(socketMock);

        // Mock the SSLParameters (the class that performs configuration)
        SSLParameters parametersMock = mock(SSLParameters.class);

        // Create the factory under test and inject the mocks
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The production class provides setters for the two collaborators.
        // If they are not present, reflection would be required – the setters exist
        // in the current Logback version.
        factory.setDelegate(delegateMock);
        factory.setParameters(parametersMock);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert ---------------------------------------------------------
        // The socket returned by the factory must be the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate", socketMock, result);

        // Verify that the delegate was called exactly once with the supplied arguments
        verify(delegateMock, times(1)).createSocket(host, port, localHost, localPort);

        // Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parametersMock, times(1)).configure(captor.capture());

        SSLConfigurableSocket configuredSocket = captor.getValue();
        assertNotNull("Configured socket wrapper must not be null", configuredSocket);

        // The wrapper must contain the same underlying socket that the delegate created.
        // SSLConfigurableSocket stores the socket in a private field named "socket".
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(configuredSocket);
        assertSame("The SSLConfigurableSocket must wrap the delegate's socket", socketMock, innerSocket);
    }
}
