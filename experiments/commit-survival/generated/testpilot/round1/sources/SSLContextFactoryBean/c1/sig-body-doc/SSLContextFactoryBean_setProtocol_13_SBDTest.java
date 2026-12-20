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
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // set a concrete protocol and verify the private field is updated
        bean.setProtocol("TLSv1.2");
        Field protocolField = SSLContextFactoryBean.class.getDeclaredField("protocol");
        protocolField.setAccessible(true);
        assertEquals("TLSv1.2", protocolField.get(bean));

        // set the protocol to null and verify the field becomes null
        bean.setProtocol(null);
        assertNull(protocolField.get(bean));
    }
}
