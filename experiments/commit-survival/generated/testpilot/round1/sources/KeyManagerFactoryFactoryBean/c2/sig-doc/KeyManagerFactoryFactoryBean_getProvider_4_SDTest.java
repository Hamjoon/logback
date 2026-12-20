package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default the provider should be null (no explicit provider set)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that getProvider returns the value that was set
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "MyCustomProvider";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the most recent value set", anotherProvider, bean.getProvider());
    }
}
