package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProvider_15_STest {

    @Test
    public void testSetProvider() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. Normal non‑null provider
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        // The bean should retain the exact value that was set
        assertEquals("Provider should be stored unchanged", providerName, bean.getProvider());

        // 2. Setting a different provider overwrites the previous one
        String anotherProvider = "MyCustomProvider";
        bean.setProvider(anotherProvider);
        assertEquals("Provider should be overwritten with the new value", anotherProvider, bean.getProvider());

        // 3. Setting null clears the provider
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", bean.getProvider());
    }
}
