package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act – set a non‑null provider name
        bean.setProvider("MyProvider");

        // Use reflection to read the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object value = providerField.get(bean);

        // Assert – the field should contain the name we set
        assertEquals("MyProvider", value);

        // Act – set a null provider name
        bean.setProvider(null);
        Object nullValue = providerField.get(bean);

        // Assert – the field should now be null
        assertNull(nullValue);
    }
}
