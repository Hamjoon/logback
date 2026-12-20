package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getProvider()}.
 */
public class KeyManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() throws Exception {
        // Arrange: create the bean and set a known provider value via reflection
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "SunJSSE";

        // The field name is known from the source comment: "provider"
        Field providerField = bean.getClass().getDeclaredField("provider");
        providerField.setAccessible(true);
        providerField.set(bean, expectedProvider);

        // Act: retrieve the provider using the public getter
        String actualProvider = bean.getProvider();

        // Assert: the getter should return the value we set
        assertEquals("The provider returned by getProvider() should match the value set via reflection",
                     expectedProvider, actualProvider);
    }
}
