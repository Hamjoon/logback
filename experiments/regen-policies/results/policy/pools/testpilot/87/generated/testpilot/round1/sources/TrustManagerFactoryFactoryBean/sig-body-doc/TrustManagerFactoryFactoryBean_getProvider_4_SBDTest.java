package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getProvider()}.
 */
public class TrustManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the provider should be null (or empty depending on implementation)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Define a test provider name
        String expectedProvider = "TestProvider";

        // Try to set the provider via a public setter if it exists
        try {
            bean.getClass()
                .getMethod("setProvider", String.class)
                .invoke(bean, expectedProvider);
        } catch (NoSuchMethodException e) {
            // No public setter – fall back to reflection on the private field
            Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            providerField.set(bean, expectedProvider);
        }

        // Verify that getProvider returns the value we just set
        assertEquals("Provider should match the value that was set", expectedProvider, bean.getProvider());
    }
}
