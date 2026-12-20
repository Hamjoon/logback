package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_STest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a concrete provider name and verify the getter returns it
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());

        // Reset the provider to null and verify the getter reflects the change
        bean.setProvider(null);
        assertNull("Provider should be null after being reset", bean.getProvider());
    }
}
