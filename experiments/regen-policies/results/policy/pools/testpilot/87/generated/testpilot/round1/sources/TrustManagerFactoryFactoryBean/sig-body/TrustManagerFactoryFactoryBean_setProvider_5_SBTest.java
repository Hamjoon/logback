package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setProvider(String)}.
 */
public class TrustManagerFactoryFactoryBean_setProvider_5_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedProvider = "MyCustomProvider";

        // Act
        bean.setProvider(expectedProvider);

        // Use reflection to access the private 'provider' field
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        // Assert
        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);
    }
}
