package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() throws Exception {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Use reflection to set the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String expectedProvider = "MyCustomProvider";
        providerField.set(bean, expectedProvider);

        // Verify that getProvider returns the value we injected
        assertEquals("getProvider should return the value set via reflection",
                expectedProvider, bean.getProvider());
    }
}
