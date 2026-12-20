package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Test setting a non‑null provider
        String providerName = "MyProvider";
        bean.setProvider(providerName);

        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", providerName, actualProvider);

        // Test setting a null provider
        bean.setProvider(null);
        Object actualProviderAfterNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualProviderAfterNull);
    }
}
