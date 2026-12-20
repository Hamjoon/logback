package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProtocol(String)}.
 */
public class SSLContextFactoryBean_setProtocol_13_SDTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProtocol = "TLSv1.2";

        // Act
        bean.setProtocol(expectedProtocol);

        // Assert – use reflection to verify the private field was set correctly
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        Object actualProtocol = protocolField.get(bean);

        assertEquals("The protocol field should be set to the value passed to setProtocol",
                     expectedProtocol, actualProtocol);
    }
}
