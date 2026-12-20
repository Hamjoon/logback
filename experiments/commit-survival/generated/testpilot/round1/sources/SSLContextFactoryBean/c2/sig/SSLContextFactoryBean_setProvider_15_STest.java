package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#setProvider(String)}.
 * The test verifies that the provider name supplied via the setter
 * is stored correctly and can be retrieved (via the public getter
 * if present, otherwise via reflection).
 */
public class SSLContextFactoryBean_setProvider_15_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean instance
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act: set a non‑null provider name
        String providerName = "MyTestProvider";
        bean.setProvider(providerName);

        // Assert: the provider name is stored.
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        try {
            // If a getter is present, use it.
            String retrieved = (String) SSLContextFactoryBean.class
                    .getMethod("getProvider")
                    .invoke(bean);
            assertEquals("Provider should be stored and returned by getProvider()", providerName, retrieved);
        } catch (NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            Object value = providerField.get(bean);
            assertEquals("Provider field should contain the value set via setProvider()", providerName, value);
        }

        // Act: set the provider to null (clearing it)
        bean.setProvider(null);

        // Assert: the stored value is now null.
        try {
            String retrieved = (String) SSLContextFactoryBean.class
                    .getMethod("getProvider")
                    .invoke(bean);
            assertNull("Provider should be null after setting null", retrieved);
        } catch (NoSuchMethodException e) {
            Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
            providerField.setAccessible(true);
            Object value = providerField.get(bean);
            assertNull("Provider field should be null after setting null", value);
        }
    }
}
