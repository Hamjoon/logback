package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SBTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the provider should be null (no provider configured)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a concrete provider name
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Verify that the getter returns the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
