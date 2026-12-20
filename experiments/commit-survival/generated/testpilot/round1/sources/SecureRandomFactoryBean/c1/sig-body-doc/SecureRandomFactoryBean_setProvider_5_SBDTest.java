package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedProvider = "SUN";

        // Act
        bean.setProvider(expectedProvider);

        // Assert – use reflection to verify the private field was updated
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);
    }
}
