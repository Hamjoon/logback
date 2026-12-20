package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyManagerFactoryFactoryBean_getProvider_4_SBTest {

    @Test
    public void testGetProvider() throws Exception {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // 1. Verify the default state (no provider configured)
        assertNull("Provider should be null by default", bean.getProvider());

        // 2. Inject a provider value via reflection (in case a public setter is not available)
        String expectedProvider = "SunJSSE";
        Field providerField = KeyManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        providerField.set(bean, expectedProvider);

        // 3. Verify that the getter returns the injected value
        assertEquals("Getter should return the value set for provider",
                     expectedProvider, bean.getProvider());
    }
}
