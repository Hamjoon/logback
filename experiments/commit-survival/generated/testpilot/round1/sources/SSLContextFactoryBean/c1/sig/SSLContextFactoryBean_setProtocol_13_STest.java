package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_STest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean and a mock ContextAware (required by the base class)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        bean.setContext(mockContext);

        // Act: set a specific protocol and initialise the bean
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);
        bean.afterPropertiesSet();               // triggers SSLContext creation

        // Assert: the produced SSLContext must use the protocol we set
        SSLContext sslContext = bean.getObject();
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSLContext protocol should match the one set via setProtocol",
                     expectedProtocol, sslContext.getProtocol());
    }
}
