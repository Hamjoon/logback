package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default no provider should be configured
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Define a provider name and set it on the bean
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that the getter returns the value that was set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
