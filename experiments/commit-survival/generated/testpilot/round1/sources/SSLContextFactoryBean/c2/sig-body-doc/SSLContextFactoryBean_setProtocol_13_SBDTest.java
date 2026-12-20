package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SBDTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Assert – use reflection to read the private 'protocol' field
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        Object actual = protocolField.get(bean);

        assertEquals("The protocol field should be set to the value passed to setProtocol",
                     expectedProtocol, actual);
    }
}
