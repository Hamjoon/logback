package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link SSLContextFactoryBean#setProvider(String)}.
 */
public class SSLContextFactoryBean_setProvider_15_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Act – set a non‑null provider name
        bean.setProvider("TestProvider");

        // Retrieve the stored provider value (via getter if present, otherwise via reflection)
        String storedProvider;
        try {
            Method getter = SSLContextFactoryBean.class.getDeclaredMethod("getProvider");
            storedProvider = (String) getter.invoke(bean);
        } catch (NoSuchMethodException e) {
            // Fallback: direct field access
            Field field = SSLContextFactoryBean.class.getDeclaredField("provider");
            field.setAccessible(true);
            storedProvider = (String) field.get(bean);
        }

        // Assert – the provider name should be stored correctly
        assertEquals("TestProvider", storedProvider);

        // Act – set a null provider name
        bean.setProvider(null);

        // Retrieve again
        try {
            Method getter = SSLContextFactoryBean.class.getDeclaredMethod("getProvider");
            storedProvider = (String) getter.invoke(bean);
        } catch (NoSuchMethodException e) {
            Field field = SSLContextFactoryBean.class.getDeclaredField("provider");
            field.setAccessible(true);
            storedProvider = (String) field.get(bean);
        }

        // Assert – the stored value should now be null
        assertNull(storedProvider);
    }
}
