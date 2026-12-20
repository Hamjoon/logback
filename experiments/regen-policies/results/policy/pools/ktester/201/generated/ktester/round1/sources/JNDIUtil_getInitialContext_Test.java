package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import javax.naming.spi.InitialContextFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_Test {

    /**
     * System property keys that are touched by the tests.
     */
    private static final String FACTORY_INITIAL = CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL;

    /**
     * Original values of the system properties – restored after the suite runs.
     */
    private static String originalFactoryInitial;

    /**
     * Original security manager – saved before any test that installs a custom one.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Factory that always throws a {@link NamingException} when asked for an
     * {@link Context}. Used to verify that {@code JNDIUtil.getInitialContext()}
     * propagates the exception.
     */
    public static class FailingInitialContextFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("Simulated failure in factory");
        }
    }

    /**
     * Class that exists but does NOT implement {@link InitialContextFactory}.
     * The JNDI implementation will reject it and throw a {@link NamingException}.
     */
    public static class NonImplementingFactory {
        // No implementation – just a placeholder class.
    }

    /**
     * Factory whose {@code getInitialContext} method throws an unchecked
     * {@link RuntimeException}. JNDI wraps this into a {@link NamingException},
     * which our test expects.
     */
    public static class RuntimeExceptionFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            throw new RuntimeException("Unchecked exception from factory");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original system property value.
        originalFactoryInitial = System.getProperty(FACTORY_INITIAL);
        // Preserve the original security manager (may be null).
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Force the JNDI lookup to use the mock factory for the happy‑path tests.
        System.setProperty(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the system property to its original value.
        if (originalFactoryInitial != null) {
            System.setProperty(FACTORY_INITIAL, originalFactoryInitial);
        } else {
            System.clearProperty(FACTORY_INITIAL);
        }
        // Restore any security manager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up of the system property and security manager.
        if (originalFactoryInitial != null) {
            System.setProperty(FACTORY_INITIAL, originalFactoryInitial);
        } else {
            System.clearProperty(FACTORY_INITIAL);
        }
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void getInitialContext_withoutProperties_returnsNonNullContext() throws NamingException {
        // when
        Context ctx = JNDIUtil.getInitialContext();
        // then
        Assertions.assertNotNull(ctx, "InitialContext should not be null");
    }

    @Test
    void getInitialContext_withProperties_returnsNonNullContext() throws NamingException {
        // given
        Hashtable<String, String> props = new Hashtable<>();
        props.put(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        // when
        Context ctx = JNDIUtil.getInitialContext(props);
        // then
        Assertions.assertNotNull(ctx, "InitialContext created with properties should not be null");
    }

    @Test
    void lookupString_nonExistingName_returnsNull() throws NamingException {
        // given – a context created via the mock factory
        Hashtable<String, String> props = new Hashtable<>();
        props.put(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        Context ctx = JNDIUtil.getInitialContext(props);
        // when
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        // then
        Assertions.assertNull(result, "lookupString should return null for a name that does not exist");
    }

    @Test
    void testGetInitialContext_whenFactoryThrowsNamingException() {
        // Arrange – point to a factory that deliberately throws NamingException
        System.setProperty(FACTORY_INITIAL, FailingInitialContextFactory.class.getName());
        // Act & Assert
        Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory throws it");
    }

    @Test
    void testGetInitialContext_missingFactory_shouldPropagateNamingException() {
        // Arrange – remove the property so no factory can be located
        System.clearProperty(FACTORY_INITIAL);
        // Act & Assert
        Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when no factory is configured");
    }

    @Test
    void testGetInitialContext_factoryClassNotFound_shouldPropagateNamingException() {
        // Arrange – set property to a non‑existent class name
        System.setProperty(FACTORY_INITIAL, "com.example.NonExistentFactory");
        // Act & Assert
        Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory class cannot be found");
    }

    @Test
    void testGetInitialContext_factoryDoesNotImplementInterface_shouldPropagateNamingException() {
        // Arrange – point to a class that exists but does NOT implement InitialContextFactory
        System.setProperty(FACTORY_INITIAL, NonImplementingFactory.class.getName());
        // Act & Assert
        Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory does not implement InitialContextFactory");
    }

    @Test
    void testGetInitialContext_factoryThrowsRuntimeException_shouldWrapInNamingException() {
        // Arrange – factory throws unchecked RuntimeException
        System.setProperty(FACTORY_INITIAL, RuntimeExceptionFactory.class.getName());
        // Act & Assert
        Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException wrapping the RuntimeException thrown by the factory");
    }

    @Test
    void testGetInitialContext_securityManagerBlocksPropertyAccess_shouldPropagateSecurityException() {
        // Arrange – install a SecurityManager that denies read access to the factory property
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if (FACTORY_INITIAL.equals(key)) {
                    throw new SecurityException("Access to property '" + key + "' is denied");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }
        });
        // Act & Assert
        Assertions.assertThrows(SecurityException.class, () -> JNDIUtil.getInitialContext(), "Expected SecurityException when a SecurityManager blocks property access");
    }
}
