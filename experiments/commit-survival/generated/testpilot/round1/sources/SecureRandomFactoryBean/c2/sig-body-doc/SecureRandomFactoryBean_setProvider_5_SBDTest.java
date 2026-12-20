package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SecureRandomFactoryBean#setProvider(String)}.
 * The test verifies that the internal {@code provider} field is correctly
 * updated when the setter is invoked.
 */
public class SecureRandomFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean instance
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Act: set a provider name
        String expectedProvider = "SUN";
        bean.setProvider(expectedProvider);

        // Assert: use reflection to read the private 'provider' field
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);

        assertEquals("The provider field should be set to the value passed to setProvider",
                     expectedProvider, actualProvider);
    }
}
