package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link SSLContextFactoryBean#setProtocol(String)}.
 * The test verifies that the supplied protocol string is correctly stored
 * inside the bean.  The bean does not expose a public getter for the
 * {@code protocol} field, therefore the test accesses the private field
 * via reflection.
 */
public class SSLContextFactoryBean_setProtocol_13_SBTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a specific protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert: the private 'protocol' field now holds the expected value
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        Object actual = protocolField.get(bean);
        assertEquals("The protocol field should contain the value set via setProtocol()", 
                     expectedProtocol, actual);
    }
}
