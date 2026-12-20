package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.security.SecureRandom;

/**
 * Test that {@link SecureRandomFactoryBean#setProvider(String)} correctly
 * configures the provider used to create the {@link SecureRandom} instance.
 *
 * The test uses reflection to invoke {@code afterPropertiesSet()} and
 * {@code getObject()} only if they are present in the version of
 * {@code SecureRandomFactoryBean} that is on the class‑path. This makes the
 * test robust against different Logback releases where the API may have
 * changed.
 */
public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // Use a well‑known provider that is present on standard JDKs
        String providerName = "SUN";
        bean.setProvider(providerName);

        // Initialise the bean (calls SecureRandom.getInstance with the provider)
        // Some Logback versions expose afterPropertiesSet(), others do not.
        try {
            Method after = bean.getClass().getMethod("afterPropertiesSet");
            after.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // No explicit init method – nothing to do.
        }

        // Retrieve the SecureRandom instance.
        SecureRandom secureRandom;
        try {
            Method getObject = bean.getClass().getMethod("getObject");
            secureRandom = (SecureRandom) getObject.invoke(bean);
        } catch (NoSuchMethodException e) {
            // Fallback for older versions that expose a getSecureRandom() method.
            Method getSecureRandom = bean.getClass().getMethod("getSecureRandom");
            secureRandom = (SecureRandom) getSecureRandom.invoke(bean);
        }

        assertNotNull("SecureRandom instance should be created", secureRandom);
        assertNotNull("Provider should be set on the SecureRandom instance", secureRandom.getProvider());
        assertEquals("The provider name should match the one supplied via setProvider",
                providerName, secureRandom.getProvider().getName());
    }
}
