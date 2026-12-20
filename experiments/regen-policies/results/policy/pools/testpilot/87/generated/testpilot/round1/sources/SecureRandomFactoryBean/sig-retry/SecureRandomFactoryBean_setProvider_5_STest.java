package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.security.SecureRandom;

/**
 * Test that {@link SecureRandomFactoryBean#setProvider(String)} correctly
 * influences the provider used by the created {@link SecureRandom} instance.
 *
 * The original test failed because the concrete version of
 * {@code SecureRandomFactoryBean} available on the class‑path does not expose a
 * public {@code getObject()} method (it may be a Spring {@code FactoryBean}
 * implementation or provide a different accessor).  To make the test robust
 * across different Logback versions we obtain the {@code SecureRandom}
 * instance via reflection, trying first {@code getObject()} and, if that
 * method is absent, falling back to a {@code getSecureRandom()} method.
 */
public class SecureRandomFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and choose a known provider
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String providerName = "SUN"; // "SUN" is a standard provider present on most JDKs
        bean.setProvider(providerName);

        // Act: obtain the SecureRandom instance via reflection (covers multiple API variants)
        SecureRandom secureRandom = obtainSecureRandom(bean);

        // Assert: the SecureRandom instance is created and uses the requested provider
        assertNotNull("SecureRandom instance should not be null", secureRandom);
        assertEquals("Provider name should match the one set via setProvider",
                     providerName, secureRandom.getProvider().getName());
    }

    /**
     * Retrieves the {@link SecureRandom} instance from the given bean.
     * Tries {@code getObject()} first (the Spring {@code FactoryBean} contract)
     * and, if that method does not exist, falls back to {@code getSecureRandom()}.
     *
     * @param bean the {@code SecureRandomFactoryBean} instance
     * @return the created {@code SecureRandom}
     * @throws Exception if reflection fails or the returned object is not a {@code SecureRandom}
     */
    private SecureRandom obtainSecureRandom(SecureRandomFactoryBean bean) throws Exception {
        Method method;
        try {
            // Preferred: Spring's FactoryBean method
            method = bean.getClass().getMethod("getObject");
        } catch (NoSuchMethodException e) {
            // Older Logback versions expose a different accessor
            method = bean.getClass().getMethod("getSecureRandom");
        }
        Object result = method.invoke(bean);
        if (!(result instanceof SecureRandom)) {
            throw new IllegalStateException("Returned object is not a SecureRandom: " + result);
        }
        return (SecureRandom) result;
    }
}
