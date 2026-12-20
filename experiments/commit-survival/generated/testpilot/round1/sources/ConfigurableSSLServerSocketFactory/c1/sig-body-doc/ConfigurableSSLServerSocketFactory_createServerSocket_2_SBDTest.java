package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory mockDelegate = mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSslSocket);

        // mock the parameters configuration object (real class in Logback)
        // the concrete class is SSLParametersConfiguration; we mock it via its name.
        Class<?> paramsClass = Class.forName("ch.qos.logback.core.net.ssl.SSLParametersConfiguration");
        Object mockParameters = mock(paramsClass);

        // create the factory under test
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // inject the mocks into the private fields of the factory
        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // ----- act -----------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port, backlog);

        // ----- assert ---------------------------------------------------------
        // the returned socket must be the same instance we mocked
        assertSame("Factory should return the socket produced by the delegate",
                mockSslSocket, resultSocket);

        // verify delegate was called exactly once with the supplied arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockParameters, times(1)).getClass()
                .getMethod("configure", SSLConfigurableServerSocket.class)
                .invoke(mockParameters, captor.capture());

        // The captured argument must be an SSLConfigurableServerSocket wrapping our mockSslSocket
        Object capturedArg = captor.getValue();
        assertThat("configure should receive an SSLConfigurableServerSocket",
                capturedArg, instanceOf(SSLConfigurableServerSocket.class));

        SSLConfigurableServerSocket wrapper = (SSLConfigurableServerSocket) capturedArg;
        // The wrapper should expose the same underlying SSLServerSocket
        assertSame("Wrapper must contain the original SSLServerSocket",
                mockSslSocket, wrapper.getSSLServerSocket());
    }
}
