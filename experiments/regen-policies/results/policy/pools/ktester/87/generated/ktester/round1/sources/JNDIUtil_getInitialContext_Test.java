package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import java.util.Map;
import java.util.Collections;
import java.security.Permission;
import javax.naming.spi.InitialContextFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_Test {

    /**
     * Preserve the original value of the system property that may be altered by tests.
     */
    private static String originalFactoryInitial;

    /**
     * A factory that always throws a NamingException when asked for a Context.
     */
    public static class ThrowingFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("factory‑forced exception");
        }
    }

    /**
     * A factory that returns a Mockito mock Context supplied via a static field.
     * The test method sets {@link #mockedContext} before invoking {@code getInitialContext()}.
     */
    public static class CustomFactory implements InitialContextFactory {

        // set by the test method
        static Context mockedContext;

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            return mockedContext;
        }
    }

    /**
     * A factory class with a private constructor, making it impossible for
     * {@code InitialContext} to instantiate it via reflection.
     */
    public static class UninstantiableFactory implements InitialContextFactory {

        private UninstantiableFactory() {
            // private to prevent reflective instantiation
        }

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            // never reached
            return null;
        }
    }

    /**
     * The mock factory used in the original test class (kept here for completeness).
     */
    public static class MockInitialContextFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            // Return a very small mock that behaves like the original Logback test util.
            Context mock = mock(Context.class);
            when(mock.lookup(anyString())).thenReturn(null);
            // getEnvironment() returns a Hashtable, so we must return a Hashtable, not a generic Map.
            when(mock.getEnvironment()).thenReturn(new Hashtable<>());
            return mock;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original factory property so we can restore it later.
        originalFactoryInitial = System.getProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        System.clearProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
        System.clearProperty("java.naming.provider.url");
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any property that a test might have set.
        System.clearProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
        System.clearProperty("java.naming.provider.url");
        // Reset a possible custom SecurityManager.
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original system property (if any) after the whole suite.
        if (originalFactoryInitial != null) {
            System.setProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, originalFactoryInitial);
        } else {
            System.clearProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
        }
    }

    @Test
    void defaultInitialContext_isCreated() throws NamingException {
        // GIVEN a call to the no‑arg overload
        Context ctx = JNDIUtil.getInitialContext();
        // THEN a non‑null InitialContext instance is returned
        assertNotNull(ctx, "InitialContext should not be null");
        assertTrue(ctx instanceof InitialContext, "Returned Context should be an instance of InitialContext");
    }

    @Test
    void initialContextWithProperties_usesMockFactory_andLookupReturnsNull() throws NamingException {
        // GIVEN a Hashtable that points to the MockInitialContextFactory
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        // WHEN we obtain a Context using the supplied properties
        Context ctx = JNDIUtil.getInitialContext(props);
        // THEN the context is not null and is produced by the mock factory
        assertNotNull(ctx, "Context created with properties should not be null");
        // AND a lookup for a non‑existent name returns null (the behaviour of the mock)
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        assertNull(result, "lookupString should return null for an unknown JNDI name");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - NamingException when factory throws
     *
     * The custom factory deliberately throws a NamingException. The test verifies
     * that the exception propagates out of {@code getInitialContext()}.
     */
    @Test
    void initialContext_factoryThrowsNamingException() {
        System.setProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, ThrowingFactory.class.getCanonicalName());
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException when the factory throws it");
        assertEquals("factory‑forced exception", ex.getMessage(), "Exception message should match the one thrown by the factory");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - Returns custom Context from user‑specified InitialContextFactory
     *
     * A Mockito mock Context is returned by a custom factory. The test checks that the exact
     * instance is returned.
     */
    @Test
    void initialContext_returnsCustomContextFromFactory(@Mock Context mockContext) throws Exception {
        // Prepare the factory that will hand back the mock context.
        CustomFactory.mockedContext = mockContext;
        System.setProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, CustomFactory.class.getCanonicalName());
        Context ctx = JNDIUtil.getInitialContext();
        assertSame(mockContext, ctx, "The Context returned should be the exact mock supplied by the factory");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - Honors environment properties (PROVIDER_URL)
     *
     * The test sets a provider URL via a system property, obtains a context and verifies
     * that the environment map contains the same entry.
     */
    @Test
    void initialContext_honorsProviderUrlProperty() throws NamingException {
        String providerUrl = "ldap://example.com";
        System.setProperty("java.naming.provider.url", providerUrl);
        Context ctx = JNDIUtil.getInitialContext();
        @SuppressWarnings("unchecked")
        Hashtable<String, ?> env = (Hashtable<String, ?>) ctx.getEnvironment();
        assertEquals(providerUrl, env.get("java.naming.provider.url"), "Environment should contain the provider URL that was set via system property");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - SecurityManager blocks creation
     *
     * A restrictive SecurityManager throws a SecurityException for any permission check.
     * The test expects a NamingException whose cause is a SecurityException.
     */
    @Test
    void initialContext_securityManagerBlocksCreation() {
        // Install a SecurityManager that denies everything.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                throw new SecurityException("blocked by test SecurityManager");
            }
        });
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException when SecurityManager blocks JNDI operations");
        assertTrue(ex.getCause() instanceof SecurityException, "The cause of the NamingException should be a SecurityException");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - Factory class not found
     *
     * Sets the factory property to a non‑existent class name and expects a NamingException.
     */
    @Test
    void initialContext_factoryClassNotFound() {
        System.setProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, "non.existent.FactoryClass");
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException when the factory class cannot be found");
        assertTrue(ex.getMessage().contains("ClassNotFoundException"), "Exception message should indicate a class‑loading problem");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - Factory class cannot be instantiated
     *
     * Registers a factory class with a private constructor. Instantiation should fail,
     * resulting in a NamingException.
     */
    @Test
    void initialContext_factoryCannotBeInstantiated() {
        System.setProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, UninstantiableFactory.class.getCanonicalName());
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException when the factory cannot be instantiated");
        assertTrue(ex.getMessage().contains("InstantiationException") || ex.getMessage().contains("IllegalAccessException"), "Exception message should mention instantiation problems");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - No factory configured
     *
     * Clears the factory property and also clears other standard JNDI properties.
     * The default JNDI implementation should fail, yielding a NamingException.
     */
    @Test
    void initialContext_noFactoryConfigured() {
        // No factory property and no provider URL.
        // Some JDKs may still locate a default factory; to make the test reliable we
        // also set an impossible provider URL that forces the lookup to fail.
        System.setProperty("java.naming.provider.url", "invalid://");
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException when no factory is configured");
        assertTrue(ex.getMessage().toLowerCase().contains("cannot find"), "Exception should indicate that no initial context factory could be found");
    }

    /**
     * Group: JNDIUtil.getInitialContext() - Malformed PROVIDER_URL
     *
     * Supplies an obviously malformed URL. The underlying provider should reject it,
     * causing a NamingException.
     */
    @Test
    void initialContext_malformedProviderUrl() {
        System.setProperty("java.naming.provider.url", "@@invalid@@");
        NamingException ex = assertThrows(NamingException.class, JNDIUtil::getInitialContext, "Expected NamingException for a malformed provider URL");
        assertTrue(ex.getMessage().toLowerCase().contains("url"), "Exception message should reference the malformed URL");
    }
}
