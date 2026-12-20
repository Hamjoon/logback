package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_STest {

    @Test
    public void testGetProvider() {
        // Create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Verify the default value is null (no provider set)
        assertNull("Provider should be null before being set", bean.getProvider());

        // Set a provider and verify the getter returns the same value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider getter should return the value set via setter",
                     expectedProvider, bean.getProvider());
    }
}
