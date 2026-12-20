package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProvider(String)}.
 */
public class SSLContextFactoryBean_setProvider_15_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        // Use reflection to read the private 'provider' field
        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert
        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);

        // Additional check: setting to null should clear the field
        bean.setProvider(null);
        Object clearedProvider = providerField.get(bean);
        assertNull("The provider field should be null after setting null", clearedProvider);
    }
}
