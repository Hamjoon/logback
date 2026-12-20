package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null (no value set)
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // Define a test provider name
        String expectedProvider = "MyTestProvider";

        // Set the provider using the bean's setter (if available)
        bean.setProvider(expectedProvider);

        // Verify that the getter returns the value we just set
        assertEquals("Getter should return the provider that was set", expectedProvider, bean.getProvider());
    }
}
