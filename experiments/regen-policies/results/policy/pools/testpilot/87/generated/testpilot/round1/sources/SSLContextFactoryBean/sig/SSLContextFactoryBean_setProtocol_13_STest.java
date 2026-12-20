package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProtocol_13_STest {

    @Test
    public void testSetProtocol() throws Exception {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a custom protocol
        String expectedProtocol = "TLSv1.2";
        bean.setProtocol(expectedProtocol);

        // Use reflection to read the private 'protocol' field (the getter is not part of the public API)
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        String actualProtocol = (String) protocolField.get(bean);

        // Assert: the field value matches the value supplied to setProtocol
        assertEquals("The protocol field should be updated by setProtocol()", expectedProtocol, actualProtocol);
    }
}
