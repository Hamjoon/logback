package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() throws Exception {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Use reflection to set the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        providerField.set(bean, "MyCustomProvider");

        // Verify that the getter returns the value we injected
        assertEquals("Provider getter should return the value set via reflection",
                     "MyCustomProvider", bean.getProvider());
    }
}
