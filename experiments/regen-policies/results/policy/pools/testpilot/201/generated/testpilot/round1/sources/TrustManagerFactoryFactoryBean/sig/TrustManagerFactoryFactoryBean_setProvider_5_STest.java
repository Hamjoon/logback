package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // set a non‑null provider and verify the private field is updated
        bean.setProvider("TestProvider");
        try {
            Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            assertEquals("TestProvider", providerField.get(bean));
        } catch (Exception e) {
            fail("Unable to access or verify the provider field: " + e);
        }

        // set a null provider and verify the field becomes null
        bean.setProvider(null);
        try {
            Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            assertNull(providerField.get(bean));
        } catch (Exception e) {
            fail("Unable to access or verify the provider field after setting null: " + e);
        }
    }
}
