package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setProvider_7_SBTest {

    @Test
    public void testSetProvider() {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedProvider = "SunJSSE";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to read the private 'provider' field
        try {
            Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            Object actualProvider = providerField.get(bean);
            assertEquals("The provider field should be set to the value passed to setProvider()", 
                         expectedProvider, actualProvider);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'provider' field via reflection: " + e);
        }
    }
}
