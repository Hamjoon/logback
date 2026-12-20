package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_getProvider_14_SBTest {

    @Test
    public void testGetProvider() {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // 2. After setting a non‑null value, the getter must return the same value
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Getter should return the value set via setter", expectedProvider, bean.getProvider());

        // 3. Setting an empty string should be reflected as well
        bean.setProvider("");
        assertEquals("Getter should return empty string when set to empty", "", bean.getProvider());
    }
}
