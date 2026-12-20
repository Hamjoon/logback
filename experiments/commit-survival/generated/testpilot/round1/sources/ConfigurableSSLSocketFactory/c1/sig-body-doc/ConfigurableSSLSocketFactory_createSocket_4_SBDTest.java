package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.UnknownHostException;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // Arrange ------------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(mockDelegate.createSocket("example.com", 8443)).thenReturn(mockSocket);

        // Mock the SSLParameters (the type used by ConfigurableSSLSocketFactory)
        // The actual class name in Logback is `SSLParameters`, located in the same package.
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);

        // Create the factory instance and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The fields are private; set them reflectively
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // Act ----------------------------------------------------------------
        // Call the method under test
        java.net.Socket result = factory.createSocket("example.com", 8443);

        // Assert -------------------------------------------------------------
        // The returned socket should be the same mock socket
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // Verify that the parameters.configure method was invoked exactly once
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket should wrap the same mock socket
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("Captured SSLConfigurableSocket must not be null", captured);
        // SSLConfigurableSocket provides a getSocket() method (as per Logback source)
        assertSame("SSLConfigurableSocket should wrap the delegate socket", mockSocket, captured.getSocket());
    }
}
