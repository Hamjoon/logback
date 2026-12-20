package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SBTest {

    @Test
    public void testGetProvider() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Default value should be null
        assertNull("Provider should be null before being set", bean.getProvider());

        // Set a provider and verify the getter returns it
        String expectedProvider = "MyProvider";
        bean.setProvider(expectedProvider);
        assertEquals("Getter should return the provider set via setter", expectedProvider, bean.getProvider());
    }
}
