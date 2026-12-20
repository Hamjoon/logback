package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 *
 * The test is written defensively: it works with the current Logback
 * implementation (which provides {@code afterPropertiesSet()} and
 * {@code getObject()}) as well as with older versions that expose a
 * {@code getSecureRandom()} method or only keep the generated instance
 * in a private field.
 */
public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Choose a provider that is guaranteed to exist on any standard JDK.
        Provider firstProvider = Security.getProviders()[0];
        String providerName = firstProvider.getName();

        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        // set the provider name
        bean.setProvider(providerName);

        // -----------------------------------------------------------------
        // Obtain the generated SecureRandom instance.
        // The API of SecureRandomFactoryBean has changed across Logback
        // versions, therefore we try the possible ways reflectively.
        // -----------------------------------------------------------------
        SecureRandom secureRandom = null;

        // 1. Newer versions: afterPropertiesSet() + getObject()
        try {
            Method afterProps = bean.getClass().getMethod("afterPropertiesSet");
            afterProps.invoke(bean);
            Method getObj = bean.getClass().getMethod("getObject");
            secureRandom = (SecureRandom) getObj.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // continue to the next strategy
        }

        // 2. Older versions: direct getSecureRandom()
        if (secureRandom == null) {
            try {
                Method getSecureRandom = bean.getClass().getMethod("getSecureRandom");
                secureRandom = (SecureRandom) getSecureRandom.invoke(bean);
            } catch (NoSuchMethodException ignored) {
                // continue to the next strategy
            }
        }

        // 3. Fallback: access the private field 'secureRandom'
        if (secureRandom == null) {
            Field f = bean.getClass().getDeclaredField("secureRandom");
            f.setAccessible(true);
            secureRandom = (SecureRandom) f.get(bean);
        }

        // -----------------------------------------------------------------
        // Basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("SecureRandom instance should not be null after initialization", secureRandom);
        assertNotNull("Provider of the SecureRandom instance should not be null", secureRandom.getProvider());

        // Verify that the provider used matches the one we set
        assertEquals(
                "SecureRandom should be created with the provider set via setProvider",
                providerName,
                secureRandom.getProvider().getName()
        );
    }
}
