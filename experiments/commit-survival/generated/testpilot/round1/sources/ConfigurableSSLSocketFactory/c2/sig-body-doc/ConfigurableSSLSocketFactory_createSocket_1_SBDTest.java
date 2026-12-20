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

public class ConfigurableSSLSocketFactory_createSocket_1_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the delegate SSLSocketFactory and the socket it should return
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket delegateSocket = Mockito.mock(SSLSocket.class);
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        InetAddress localAddr  = InetAddress.getByName("127.0.0.2");
        int remotePort = 8443;
        int localPort  = 0;

        Mockito.when(delegateFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(delegateSocket);

        // mock the SSL parameters object that will be asked to configure the socket
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateFactory);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- assert ---------------------------------------------------------
        // the socket returned by the factory must be the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate", delegateSocket, result);

        // the delegate must have been called exactly once with the supplied arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);

        // the parameters object must have been asked to configure a SSLConfigurableSocket
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket configured = captor.getValue();
        assertNotNull("Configured socket wrapper must not be null", configured);
        // the wrapper should hold the same underlying SSLSocket that the delegate returned
        assertThat("Wrapper must contain the delegate socket",
                configured.getSocket(), sameInstance(delegateSocket));
    }
}
