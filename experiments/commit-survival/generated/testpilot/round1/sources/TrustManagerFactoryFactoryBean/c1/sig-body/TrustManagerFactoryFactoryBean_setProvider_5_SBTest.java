package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act – set a non‑null provider
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Use reflection to read the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert – the field should contain the value we set
        assertEquals("Provider should be set to the supplied string", expectedProvider, actualProvider);

        // Act – set a null provider
        bean.setProvider(null);
        Object actualNullProvider = providerField.get(bean);

        // Assert – the field should now be null
        assertNull("Provider should be null after setting null", actualNullProvider);
    }
}
