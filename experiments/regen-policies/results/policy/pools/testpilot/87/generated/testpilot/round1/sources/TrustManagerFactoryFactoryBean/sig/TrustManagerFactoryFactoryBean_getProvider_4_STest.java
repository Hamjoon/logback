package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Verify the default provider is null (or empty, depending on implementation)
        assertNull("Default provider should be null", bean.getProvider());

        // Set a specific provider and verify that getProvider returns it
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value set via setProvider", expectedProvider, bean.getProvider());
    }
}
