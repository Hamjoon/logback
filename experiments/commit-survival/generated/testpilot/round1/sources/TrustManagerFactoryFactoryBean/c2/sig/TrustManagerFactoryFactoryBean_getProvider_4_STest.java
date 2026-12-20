package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_STest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null (no provider set)
        assertNull("Provider should be null before any setter call", bean.getProvider());

        // Define a sample provider name
        String expectedProvider = "SunJSSE";

        // Set the provider using the bean's setter
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "MyCustomProvider";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the latest value set", anotherProvider, bean.getProvider());

        // Finally, reset to null and verify
        bean.setProvider(null);
        assertNull("Provider should be null after resetting to null", bean.getProvider());
    }
}
