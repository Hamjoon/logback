package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProtocol_12_STest {

    @Test
    public void testGetProtocol() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Verify the default protocol (as defined by the implementation)
        assertEquals("Default protocol should be SSL", "SSL", bean.getProtocol());

        // Define a test protocol value
        String expectedProtocol = "TLSv1.2";

        // Set the protocol using the bean's setter (standard JavaBean pattern)
        bean.setProtocol(expectedProtocol);

        // Retrieve the protocol and verify it matches the value we set
        String actualProtocol = bean.getProtocol();
        assertEquals(
                "The protocol returned by getProtocol() should match the value set via setProtocol()",
                expectedProtocol,
                actualProtocol);
    }
}
