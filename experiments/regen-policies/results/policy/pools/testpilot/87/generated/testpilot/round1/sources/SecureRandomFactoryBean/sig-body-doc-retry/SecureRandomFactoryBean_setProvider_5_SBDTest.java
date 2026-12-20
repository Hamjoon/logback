package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.SecureRandom;

import static org.junit.Assert.*;

public class SecureRandomFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean and set a known JCA provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");

        // Act & Assert 1: the private field 'provider' must contain the value we set
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String actualProvider = (String) providerField.get(bean);
        assertEquals("SUN", actualProvider);

        // Act & Assert 2: obtain a SecureRandom instance via the bean's public API.
        // The method may be named getObject() (Spring's FactoryBean) or getSecureRandom()
        // depending on the Logback version. Use reflection to stay compatible.
        Method factoryMethod;
        try {
            factoryMethod = bean.getClass().getMethod("getObject");
        } catch (NoSuchMethodException e) {
            // fallback for older Logback versions
            factoryMethod = bean.getClass().getMethod("getSecureRandom");
        }
        Object result = factoryMethod.invoke(bean);
        assertNotNull("SecureRandom instance should not be null", result);
        assertTrue("Result should be a SecureRandom", result instanceof SecureRandom);
        SecureRandom secureRandom = (SecureRandom) result;

        // Assert that the SecureRandom instance was created with the requested provider
        assertEquals("SecureRandom should be created with the SUN provider",
                "SUN", secureRandom.getProvider().getName());
    }
}
