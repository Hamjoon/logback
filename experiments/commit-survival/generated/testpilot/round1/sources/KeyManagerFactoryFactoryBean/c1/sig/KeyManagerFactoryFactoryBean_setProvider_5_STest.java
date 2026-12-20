package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class KeyManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String providerName = "SunJSSE";

        // Act – set a non‑null provider
        bean.setProvider(providerName);

        // Assert – the internal 'provider' field should contain the supplied value
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object storedProvider = providerField.get(bean);
        assertThat(storedProvider, Matchers.equalTo(providerName));

        // Act – set a null provider (clears the field)
        bean.setProvider(null);

        // Assert – the internal field should now be null
        Object clearedProvider = providerField.get(bean);
        assertNull(clearedProvider);
    }
}
