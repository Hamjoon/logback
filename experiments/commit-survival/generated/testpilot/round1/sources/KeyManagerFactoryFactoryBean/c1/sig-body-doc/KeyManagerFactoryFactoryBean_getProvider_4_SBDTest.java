package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getProvider()}.
 */
public class KeyManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() throws Exception {
        // Arrange: create the bean and inject a provider value via reflection
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "MyTestProvider";

        // The field name in the source comment is "provider"
        Field providerField = bean.getClass().getDeclaredField("provider");
        providerField.setAccessible(true);
        providerField.set(bean, expectedProvider);

        // Act: retrieve the provider via the public getter
        String actualProvider = bean.getProvider();

        // Assert: the getter should return the value we injected
        assertEquals("The provider returned by getProvider() should match the injected value",
                     expectedProvider, actualProvider);
    }
}
