package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getProtocol_12_SBTest {

    @Test
    public void testGetProtocol() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. When no protocol is set, the default should be returned
        String defaultProtocol = bean.getProtocol();
        assertThat("Default protocol should be SSL.DEFAULT_PROTOCOL",
                defaultProtocol, equalTo(SSL.DEFAULT_PROTOCOL));

        // 2. Set a custom protocol and verify it is returned
        String customProtocol = "TLSv1.2";
        bean.setProtocol(customProtocol);
        String returnedProtocol = bean.getProtocol();
        assertThat("Custom protocol should be returned after being set",
                returnedProtocol, equalTo(customProtocol));
    }
}
