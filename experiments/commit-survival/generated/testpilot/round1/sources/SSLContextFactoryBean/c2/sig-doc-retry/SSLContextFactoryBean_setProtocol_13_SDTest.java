package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SDTest {

    @Test
    public void testSetProtocol() {
        // Arrange: create the bean and a mock Context (required for internal logging)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        Context mockContext = Mockito.mock(Context.class);
        bean.setContext(mockContext);

        // Act: set a known protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the protocol is stored and can be retrieved via the getter
        assertEquals("The protocol set should be returned by getProtocol()", 
                     expectedProtocol, bean.getProtocol());
    }
}
