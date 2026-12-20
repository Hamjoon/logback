package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_SBTest {

    @Test
    public void testGetProtocol() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no protocol is set, the default protocol should be returned
        assertEquals("Default protocol should be SSL.DEFAULT_PROTOCOL when none is set",
                SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // 2. When a custom protocol is set, that value should be returned
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        assertEquals("Custom protocol should be returned after being set",
                customProtocol, bean.getProtocol());
    }
}
