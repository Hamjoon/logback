package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLContext;

/**
 * Tests the {@link SSLContextFactoryBean#createContext(ContextAware)} method.
 */
public class SSLContextFactoryBean_createContext_1_SBDTest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean with default settings (protocol = TLS, no provider)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLS"); // explicit, though TLS is the default

        // Mock a ContextAware to capture the info message
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: the returned SSLContext is not null and uses the requested protocol
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSLContext protocol should be TLS", "TLS", sslContext.getProtocol());

        // Capture the argument passed to addInfo and verify the call happened exactly once
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockContext, Mockito.times(1)).addInfo(captor.capture());

        String loggedMessage = captor.getValue();
        assertThat("Logged message should contain protocol and provider information",
                loggedMessage, Matchers.allOf(
                        Matchers.containsString("SSL protocol 'TLS'"),
                        Matchers.containsString("provider")
                ));
    }
}
