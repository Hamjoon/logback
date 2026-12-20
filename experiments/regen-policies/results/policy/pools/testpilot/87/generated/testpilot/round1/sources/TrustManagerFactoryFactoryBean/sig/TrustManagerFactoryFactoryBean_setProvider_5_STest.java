package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

// ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean
// public void setProvider(String provider)
public class TrustManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // set a non‑null provider and verify the internal state via reflection
        String providerName = "TestProvider";
        bean.setProvider(providerName);
        try {
            Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            Object actual = providerField.get(bean);
            assertEquals("Provider should be set to the supplied value", providerName, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking non‑null provider: " + e);
        }

        // set a null provider and verify that the internal field becomes null
        bean.setProvider(null);
        try {
            Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            Object actual = providerField.get(bean);
            assertNull("Provider should be null after setting null", actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking null provider: " + e);
        }
    }
}
