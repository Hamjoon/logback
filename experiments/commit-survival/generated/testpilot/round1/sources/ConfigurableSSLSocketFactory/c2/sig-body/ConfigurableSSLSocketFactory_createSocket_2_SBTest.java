package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import ch.qos.logback.core.net.ssl.SSLParameters;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.argThat;

public class ConfigurableSSLSocketFactory_createSocket_2_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // arrange
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 443;

        SSLSocket delegateSocket = Mockito.mock(SSLSocket.class);
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(delegateFactory.createSocket(host, port)).thenReturn(delegateSocket);

        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // try to use public setters; if they do not exist, fall back to reflection
        try {
            factory.getClass()
                    .getMethod("setDelegate", SSLSocketFactory.class)
                    .invoke(factory, delegateFactory);
            factory.getClass()
                    .getMethod("setParameters", SSLParameters.class)
                    .invoke(factory, parameters);
        } catch (NoSuchMethodException ignored) {
            java.lang.reflect.Field delegateField = ConfigurableSSLSocketFactory.class
                    .getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(factory, delegateFactory);

            java.lang.reflect.Field paramsField = ConfigurableSSLSocketFactory.class
                    .getDeclaredField("parameters");
            paramsField.setAccessible(true);
            paramsField.set(factory, parameters);
        }

        // act
        Socket result = factory.createSocket(host, port);

        // assert – the socket returned is the one produced by the delegate
        assertSame("Returned socket should be the delegate socket", delegateSocket, result);

        // assert – the parameters object was asked to configure a wrapper around the delegate socket
        Mockito.verify(parameters).configure(argThat(new ArgumentMatcher<SSLConfigurableSocket>() {
            @Override
            public boolean matches(SSLConfigurableSocket argument) {
                return argument != null && argument.getSocket() == delegateSocket;
            }

            @Override
            public String toString() {
                return "SSLConfigurableSocket wrapping the delegate socket";
            }
        }));
    }
}
