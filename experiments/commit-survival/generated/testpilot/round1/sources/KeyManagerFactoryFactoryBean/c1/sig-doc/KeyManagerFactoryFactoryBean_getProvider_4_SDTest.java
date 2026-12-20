package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default the provider should be null (no provider configured)
        assertNull("Provider should be null before any configuration", bean.getProvider());

        // Configure a provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // The getter should now return the configured provider name
        assertEquals("Provider should match the value set via setProvider()", expectedProvider, bean.getProvider());

        // Change the provider to another value and verify again
        String anotherProvider = "MyCustomProvider";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should reflect the latest value set", anotherProvider, bean.getProvider());
    }
}
