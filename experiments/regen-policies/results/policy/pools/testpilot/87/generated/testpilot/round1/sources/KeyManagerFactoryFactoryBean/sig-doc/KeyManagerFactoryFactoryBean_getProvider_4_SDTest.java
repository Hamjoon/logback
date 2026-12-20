package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getProvider_4_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default no provider should be configured
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);

        // Verify that the getter returns the value that was set
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());
    }
}
