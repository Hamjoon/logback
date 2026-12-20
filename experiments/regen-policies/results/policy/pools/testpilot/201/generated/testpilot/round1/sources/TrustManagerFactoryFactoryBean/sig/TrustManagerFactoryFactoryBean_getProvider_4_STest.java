package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a specific provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value that was set
        assertEquals("Provider should match the value that was set", expectedProvider, bean.getProvider());
    }
}
