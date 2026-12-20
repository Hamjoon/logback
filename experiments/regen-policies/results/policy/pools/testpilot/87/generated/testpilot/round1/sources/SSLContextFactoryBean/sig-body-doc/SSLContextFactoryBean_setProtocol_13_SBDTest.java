package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link SSLContextFactoryBean#setProtocol(String)}.
 * The test verifies that the supplied protocol string is stored correctly
 * in the private {@code protocol} field of {@link SSLContextFactoryBean}.
 */
public class SSLContextFactoryBean_setProtocol_13_SBDTest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProtocol = "TLSv1.2";

        // Act
        bean.setProtocol(expectedProtocol);

        // Assert – use reflection to read the private field
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        Object actual = protocolField.get(bean);

        assertEquals("The protocol field should contain the value passed to setProtocol",
                     expectedProtocol, actual);
    }
}
