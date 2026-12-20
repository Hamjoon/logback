package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act: set a non‑null provider name
        String providerName = "MyCustomProvider";
        bean.setProvider(providerName);

        // Use reflection to read the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object fieldValue = providerField.get(bean);

        // Assert: the field should contain the value we set
        assertEquals("Provider field should be set to the supplied value", providerName, fieldValue);

        // Act: set the provider to null (clearing it)
        bean.setProvider(null);
        Object clearedValue = providerField.get(bean);

        // Assert: the field should now be null
        assertNull("Provider field should be null after setting null", clearedValue);
    }
}
