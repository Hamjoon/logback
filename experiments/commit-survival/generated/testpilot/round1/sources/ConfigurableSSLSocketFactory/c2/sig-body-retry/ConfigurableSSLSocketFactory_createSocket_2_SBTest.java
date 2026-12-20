package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ConfigurableSSLSocketFactory_createSocket_2_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // arrange
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 443;

        // mock the socket that the delegate factory will return
        SSLSocket delegateSocket = Mockito.mock(SSLSocket.class);

        // mock the delegate factory and make it return the delegate socket
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(delegateFactory.createSocket(host, port)).thenReturn(delegateSocket);

        // mock the parameters configuration object
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);

        // create the factory under test using the constructor that accepts the two collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegateFactory);

        // act
        Socket result = factory.createSocket(host, port);

        // assert – the socket returned is the wrapper that the factory created
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters).configure(captor.capture());

        SSLConfigurableSocket wrapperPassedToConfigure = captor.getValue();
        assertSame("Factory should return the socket it configured", wrapperPassedToConfigure, result);

        // the wrapper must delegate to the socket produced by the delegate factory
        assertTrue("Wrapper should expose the delegate socket",
                wrapperPassedToConfigure.getSocket() == delegateSocket);
    }
}
