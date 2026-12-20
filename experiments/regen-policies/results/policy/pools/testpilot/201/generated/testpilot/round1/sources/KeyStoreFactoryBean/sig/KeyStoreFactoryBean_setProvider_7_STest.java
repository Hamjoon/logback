package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setProvider(String)}.
 */
public class KeyStoreFactoryBean_setProvider_7_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedProvider = "SUN";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – verify that the private field "provider" now holds the expected value.
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("The provider field should be set to the value passed to setProvider()", 
                     expectedProvider, actualProvider);
    }
}
