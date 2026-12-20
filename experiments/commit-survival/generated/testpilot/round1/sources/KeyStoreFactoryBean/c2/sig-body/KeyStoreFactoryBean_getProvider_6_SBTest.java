package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getProvider_6_SBTest {

    @Test
    public void testGetProvider() {
        // Create a fresh bean – no provider has been configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1. The default value should be null.
        assertNull("Provider should be null before any value is set", bean.getProvider());

        // 2. After setting a non‑empty provider, getProvider must return the same value.
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);
        assertEquals("Provider should match the value that was set", expectedProvider, bean.getProvider());

        // 3. Setting an empty string is also allowed and should be returned unchanged.
        bean.setProvider("");
        assertEquals("Provider should be the empty string after being set to \"\"", "", bean.getProvider());
    }
}
