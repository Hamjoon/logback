package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SDTest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // By default the provider should be null (no provider configured)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Set a provider name and verify that the getter returns the same value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());
    }
}
