package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Verify the default provider is null (or empty, depending on implementation)
        // The contract of getProvider() does not guarantee a non‑null value when nothing is set.
        assertNull("Provider should be null before any value is set", bean.getProvider());

        // Define a test provider name
        String testProvider = "SunJSSE";

        // Set the provider using the public setter (if available)
        // If the setter does not exist, this line will cause a compilation error,
        // indicating that the class under test does not expose a mutator for the provider.
        bean.setProvider(testProvider);

        // Verify that getProvider() returns the value that was set
        assertEquals("Provider should match the value set via setProvider()", testProvider, bean.getProvider());
    }
}
