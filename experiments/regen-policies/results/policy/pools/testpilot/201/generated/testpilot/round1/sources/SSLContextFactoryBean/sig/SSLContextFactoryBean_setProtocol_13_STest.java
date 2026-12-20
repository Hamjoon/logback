package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_STest {

    @Test
    public void testSetProtocol() {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        String expectedProtocol = "TLSv1.3";

        // Act
        bean.setProtocol(expectedProtocol);

        // Assert
        assertEquals("The protocol set via setProtocol should be returned by getProtocol",
                     expectedProtocol, bean.getProtocol());
    }
}
