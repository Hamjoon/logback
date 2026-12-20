package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean – by default no provider should be configured
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a concrete provider name and verify the getter returns it
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        assertEquals("Provider getter should return the value set via setter",
                     providerName, bean.getProvider());

        // Setting an empty string should be reflected as‑is
        bean.setProvider("");
        assertEquals("Provider getter should return empty string when set to empty",
                     "", bean.getProvider());

        // Reset to null explicitly (if the setter accepts null) and verify
        bean.setProvider(null);
        assertNull("Provider should be null after being set to null", bean.getProvider());
    }
}
