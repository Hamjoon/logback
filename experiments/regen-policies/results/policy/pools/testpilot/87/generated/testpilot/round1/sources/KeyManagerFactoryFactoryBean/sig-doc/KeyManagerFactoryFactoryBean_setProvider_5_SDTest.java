package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#setProvider(String)}.
 */
public class KeyManagerFactoryFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "SunJSSE";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – verify that the private field "provider" now holds the expected value.
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String actualProvider = (String) providerField.get(bean);
        assertEquals("The provider should be set to the value passed to setProvider()", expectedProvider, actualProvider);

        // Additional check: setting the provider to null should result in a null field value.
        bean.setProvider(null);
        String nullProvider = (String) providerField.get(bean);
        assertNull("The provider field should be null after setting a null provider", nullProvider);
    }
}
