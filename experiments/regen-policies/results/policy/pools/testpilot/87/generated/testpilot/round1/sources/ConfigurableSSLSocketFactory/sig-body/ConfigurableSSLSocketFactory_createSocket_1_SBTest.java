package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@code ConfigurableSSLSocketFactory#createSocket(InetAddress,int,InetAddress,int)} method.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the exact arguments.</li>
 *   <li>The socket returned by the delegate is returned to the caller.</li>
 *   <li>The {@link SSLParameters} instance is asked to configure a wrapper around the created socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SBTest {

    @Test
    public void testCreateSocket() throws IOException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange ---------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLParameters that will be asked to configure the socket
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockedSocket = Mockito.mock(SSLSocket.class);

        // Sample addresses and ports
        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        int remotePort = 1234;
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int localPort = 5678;

        // Configure the delegate to return the mocked socket
        Mockito.when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockedSocket);

        // Create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // ----- act -------------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- assert ----------------------------------------------------------
        // The socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockedSocket, result);

        // Verify that the delegate was called exactly once with the supplied arguments
        Mockito.verify(delegate, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);

        // Capture the argument passed to SSLParameters.configure(...)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        Object configureArg = captor.getValue();
        // The argument must be an instance of SSLConfigurableSocket
        assertThat("configure() should receive an SSLConfigurableSocket",
                configureArg, Matchers.instanceOf(SSLConfigurableSocket.class));

        // The wrapped socket inside SSLConfigurableSocket must be the same as the mocked socket
        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) configureArg;
        // Use reflection because the wrapped socket field is private
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(wrapper);
        assertSame("The SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockedSocket, innerSocket);
    }
}
