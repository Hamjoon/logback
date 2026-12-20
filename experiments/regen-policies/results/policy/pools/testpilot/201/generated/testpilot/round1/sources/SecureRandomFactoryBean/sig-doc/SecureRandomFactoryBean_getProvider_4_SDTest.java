package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. By default the provider should be null (no provider configured)
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // 2. Set a known provider name and verify the getter returns it
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());

        // 3. Change the provider to another value and verify again
        String anotherProvider = "BC";
        bean.setProvider(anotherProvider);
        assertEquals("Provider getter should reflect the most recent value set",
                     anotherProvider, bean.getProvider());
    }
}
