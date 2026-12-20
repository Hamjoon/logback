package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLContextFactoryBean_setProvider_15_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Test setting a non‑null provider
        String providerName = "MyCustomProvider";
        bean.setProvider(providerName);

        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", providerName, actualProvider);

        // Test setting a null provider
        bean.setProvider(null);
        Object nullProvider = providerField.get(bean);
        assertNull("Provider should be null after setting null", nullProvider);
    }
}
