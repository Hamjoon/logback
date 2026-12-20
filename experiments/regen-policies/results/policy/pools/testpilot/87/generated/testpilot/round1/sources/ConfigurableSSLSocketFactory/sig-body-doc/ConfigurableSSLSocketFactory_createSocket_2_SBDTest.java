package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.*;

public class ConfigurableSSLSocketFactory_createSocket_2_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        // mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        // any host/port values are fine
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        Mockito.when(delegate.createSocket(host, port)).thenReturn(mockSocket);

        // mock the SSLParameters that will be asked to configure the socket
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // instantiate the factory and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // ----- assert --------------------------------------------------------
        // the factory must return the exact socket produced by the delegate
        assertSame("Returned socket should be the one created by the delegate",
                mockSocket, result);

        // the delegate must have been called once with the supplied host/port
        Mockito.verify(delegate, Mockito.times(1)).createSocket(host, port);

        // the parameters.configure method must have been invoked with an
        // SSLConfigurableSocket that wraps the mock SSLSocket
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        Object configurableSocket = captor.getValue();
        assertNotNull("configure should receive a non‑null argument", configurableSocket);
        // the argument class name should end with SSLConfigurableSocket
        assertTrue("Argument should be an SSLConfigurableSocket",
                configurableSocket.getClass().getSimpleName().endsWith("SSLConfigurableSocket"));

        // inspect the private field that holds the underlying SSLSocket
        Field innerSocketField;
        try {
            innerSocketField = configurableSocket.getClass().getDeclaredField("socket");
        } catch (NoSuchFieldException e) {
            // some versions name the field 'delegate' instead of 'socket'
            innerSocketField = configurableSocket.getClass().getDeclaredField("delegate");
        }
        innerSocketField.setAccessible(true);
        Object innerSocket = innerSocketField.get(configurableSocket);
        assertSame("The SSLConfigurableSocket must wrap the mock SSLSocket",
                mockSocket, innerSocket);
    }
}
