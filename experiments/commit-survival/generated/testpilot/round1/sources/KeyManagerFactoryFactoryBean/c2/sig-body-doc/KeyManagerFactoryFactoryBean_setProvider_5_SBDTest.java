package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link KeyManagerFactoryFactoryBean#setProvider(String)}.
 * The test verifies that the provider name supplied to {@code setProvider}
 * is stored correctly in the private {@code provider} field.
 */
public class KeyManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "SunJSSE";

        // Act
        bean.setProvider(expectedProvider);

        // Use reflection to read the private 'provider' field
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert
        assertEquals("The provider field should contain the value passed to setProvider",
                     expectedProvider, actualProvider);

        // Additional check: setting a null provider should result in a null field value
        bean.setProvider(null);
        Object nullProvider = providerField.get(bean);
        assertNull("The provider field should be null after setting a null provider", nullProvider);
    }
}
