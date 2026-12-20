package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.anyOf;

/**
 * Tests for {@link SSLContextFactoryBean#getProtocol()}.
 */
public class SSLContextFactoryBean_getProtocol_12_SDTest {

    @Test
    public void testGetProtocol() {
        // Create the bean with no protocol configured.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // The default protocol should be returned (Logback may use "TLS" or "SSL" as the default,
        // depending on the version/runtime).  Accept either value.
        String defaultProtocol = bean.getProtocol();
        assertThat("Default protocol should be TLS or SSL when none is configured",
                defaultProtocol, anyOf(is("TLS"), is("SSL")));

        // Configure a custom protocol and verify that the getter returns it.
        bean.setProtocol("SSL");
        String customProtocol = bean.getProtocol();
        assertThat("Custom protocol should be returned after being set",
                customProtocol, Matchers.is("SSL"));
    }
}
