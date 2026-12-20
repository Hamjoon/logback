package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SecureRandomFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // first, set a non‑null provider and verify the private field is updated
        String providerName = "SUN";
        bean.setProvider(providerName);
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        assertEquals("Provider should be set to the supplied value", providerName, providerField.get(bean));

        // then, set the provider to null and verify the field reflects the change
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", providerField.get(bean));
    }
}
