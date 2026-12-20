package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SBTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a specific protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the private field 'protocol' now holds the expected value
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        String actualProtocol = (String) protocolField.get(bean);
        assertEquals("The protocol field should be set to the value passed to setProtocol()", 
                     expectedProtocol, actualProtocol);
    }
}
