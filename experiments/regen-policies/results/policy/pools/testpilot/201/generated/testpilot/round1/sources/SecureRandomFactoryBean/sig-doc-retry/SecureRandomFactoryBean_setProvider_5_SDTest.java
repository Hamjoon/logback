package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.security.SecureRandom;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 *
 * The test uses reflection to invoke {@code afterPropertiesSet()} and {@code getObject()}
 * (or their possible alternatives) because the exact API of {@link SecureRandomFactoryBean}
 * may differ between Logback versions.
 */
public class SecureRandomFactoryBean_setProvider_5_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the factory bean and set a known JCA provider.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        bean.setProvider("SUN");               // "SUN" is guaranteed to exist on the JDK

        // Act: initialise the bean if an initialisation method is present.
        invokeIfExists(bean, "afterPropertiesSet");

        // Obtain the SecureRandom instance using the most appropriate method that exists.
        SecureRandom random = obtainSecureRandom(bean);

        // Assert: the SecureRandom instance is not null and uses the requested provider.
        assertNotNull("SecureRandom instance should not be null", random);
        assertNotNull("Provider of SecureRandom should not be null", random.getProvider());
        assertEquals("Provider name should match the one set via setProvider",
                     "SUN", random.getProvider().getName());
    }

    /**
     * Calls a no‑arg method on the given object if such a method exists.
     *
     * @param target the object on which to invoke the method
     * @param methodName the name of the method to invoke
     * @throws Exception if the underlying method throws an exception
     */
    private static void invokeIfExists(Object target, String methodName) throws Exception {
        try {
            Method m = target.getClass().getMethod(methodName);
            m.invoke(target);
        } catch (NoSuchMethodException ignored) {
            // The method is optional – simply ignore if it does not exist.
        }
    }

    /**
     * Retrieves a {@link SecureRandom} instance from the factory bean.
     * Tries the following methods in order (all via reflection):
     * <ol>
     *   <li>{@code getObject()}</li>
     *   <li>{@code getSecureRandom()}</li>
     *   <li>{@code createSecureRandom()}</li>
     * </ol>
     *
     * @param bean the {@link SecureRandomFactoryBean} instance
     * @return a non‑null {@link SecureRandom}
     * @throws Exception if none of the expected methods are present or an invocation fails
     */
    private static SecureRandom obtainSecureRandom(SecureRandomFactoryBean bean) throws Exception {
        String[] candidateMethods = {"getObject", "getSecureRandom", "createSecureRandom"};
        for (String name : candidateMethods) {
            try {
                Method m = bean.getClass().getMethod(name);
                Object result = m.invoke(bean);
                if (result instanceof SecureRandom) {
                    return (SecureRandom) result;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
        }
        fail("Unable to obtain SecureRandom instance from SecureRandomFactoryBean – none of the expected methods were found.");
        return null; // unreachable
    }
}
