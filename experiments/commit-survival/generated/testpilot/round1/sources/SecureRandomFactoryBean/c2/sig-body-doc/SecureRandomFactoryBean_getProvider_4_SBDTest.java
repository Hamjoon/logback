package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Default provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a provider name and verify the getter returns it
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter", expectedProvider, bean.getProvider());

        // Reset to null and verify again
        bean.setProvider(null);
        assertNull("Provider should be null after being reset", bean.getProvider());
    }
}
