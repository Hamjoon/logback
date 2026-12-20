package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null (or whatever the implementation defines)
        assertNull("Provider should be null before any setter call", bean.getProvider());

        // Set a concrete provider name and verify the getter returns it
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        assertEquals("Getter should return the provider set via setter", providerName, bean.getProvider());

        // Change the provider to an empty string and verify again
        bean.setProvider("");
        assertEquals("Getter should correctly handle empty string provider", "", bean.getProvider());
    }
}
