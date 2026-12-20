package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SDTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean and a mock ContextAware (required by the bean's internal logic)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        // The bean implements ContextAwareBase, so we can set the context via the inherited method.
        // If the concrete class does not expose a setter, this call is a no‑op for the purpose of the test.
        bean.setContextAware(mockContext);

        // Act: set a specific protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the private field 'protocol' now holds the value we set.
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        String actualProtocol = (String) protocolField.get(bean);
        assertEquals("The protocol field should contain the value passed to setProtocol()", 
                     expectedProtocol, actualProtocol);
    }
}
