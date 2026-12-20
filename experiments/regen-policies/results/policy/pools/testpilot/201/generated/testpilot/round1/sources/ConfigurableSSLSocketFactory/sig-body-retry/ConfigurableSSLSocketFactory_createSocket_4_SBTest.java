package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mocks for the collaborators
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        String host = "example.com";
        int port = 443;

        // delegate should return the mocked SSLSocket
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // instance under test – use the constructor that accepts the collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // ----- assert --------------------------------------------------------
        // the socket returned by the factory must be the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);

        // the parameters object must have been asked to configure the socket wrapper
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters).configure(captor.capture());

        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to parameters.configure must not be null", wrapper);

        // the wrapper must contain the same underlying SSLSocket that the delegate created
        Field innerSocketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        innerSocketField.setAccessible(true);
        Object inner = innerSocketField.get(wrapper);
        assertSame("Wrapper must contain the original SSLSocket", mockSocket, inner);
    }
}
