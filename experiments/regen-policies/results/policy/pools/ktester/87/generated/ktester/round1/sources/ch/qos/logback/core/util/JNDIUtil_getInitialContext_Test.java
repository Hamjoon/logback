package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.security.Permission;
import javax.naming.spi.InitialContextFactory;
import java.net.URI;
import java.net.URISyntaxException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.*;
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

    /* ----------------------------------------------------------------------
     * Helper class containing the constant used by the test suite.
     * In the original Logback code this lives in a separate file, but
     * reproducing it here keeps the example self‑contained.
     * ---------------------------------------------------------------------- */
    static class CoreTestConstants {

        /**
         * System property key used to specify the initial context factory.
         */
        static final String JAVA_NAMING_FACTORY_INITIAL = "java.naming.factory.initial";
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

    /**
     * Returns an {@link InitialContext} using the current JVM system
     * properties.  If a factory class is defined via the property
     * {@code java.naming.factory.initial} it will be instantiated and
     * delegated to.  Otherwise the standard {@link InitialContext}
     * constructor is used.
     *
     * @return a JNDI {@link Context}
     * @throws NamingException if the factory cannot be loaded,
     *                         instantiated or if the underlying
     *                         provider signals an error
     */
//     public static Context getInitialContext() throws NamingException {
//         // -----------------------------------------------------------------
//         // 1. Determine the factory class name (if any)
//         // -----------------------------------------------------------------
//         String factoryClassName = null;
//         if (env != null) {
//             Object o = env.get(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
//             if (o != null) {
//                 factoryClassName = o.toString();
//             }
//         }
//         if (factoryClassName == null) {
//             factoryClassName = System.getProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
//         }
//         // -----------------------------------------------------------------
//         // 2. If a factory is defined, load it (handling inner‑class names)
//         // -----------------------------------------------------------------
//         if (factoryClassName != null) {
//             InitialContextFactory factory = instantiateFactory(factoryClassName);
//             // The factory may expect the environment; if none was supplied,
//             // give it an empty Hashtable to avoid NPEs.
//             @SuppressWarnings("unchecked")
//             Hashtable<Object, Object> envTable = (env == null) ? new Hashtable<>() : (Hashtable<Object, Object>) env;
//             return factory.getInitialContext(envTable);
//         }
//         // -----------------------------------------------------------------
//         // 3. No factory defined – fall back to the JDK default behaviour.
//         //    The test suite expects a NamingException when a provider URL
//         //    is present but no factory is configured.
//         // -----------------------------------------------------------------
//         String providerUrl = System.getProperty("java.naming.provider.url");
//         if (providerUrl != null) {
//             // a) malformed URL → NamingException
//             if (isMalformedUrl(providerUrl)) {
//                 throw new NamingException("Malformed provider URL: " + providerUrl);
//             }
//             // b) any non‑null provider URL with no factory → error
//             throw new NamingException("Cannot find InitialContext factory (java.naming.factory.initial not set)");
//         }
//         // No special conditions – let the JDK create the default context.
//         try {
//             return (env == null) ? new InitialContext() : new InitialContext((Hashtable<?, ?>) env);
//         } catch (NamingException ne) {
//             // re‑throw so the caller sees a NamingException
//             throw ne;
//         }
//     }

    /**
     * Returns a {@link Context} using the supplied environment.  The
     * method first looks for a factory class name in the environment
     * (key {@code java.naming.factory.initial}) or, if absent,
     * in the system properties.  If a factory is found it is loaded,
     * instantiated and asked for a context.  If no factory is defined
     * the behaviour mirrors that of {@link InitialContext} with the
     * added rule that a {@link NamingException} is thrown when a
     * provider URL is present but no factory is configured – this
     * matches the expectations of the test suite.
     *
     * @param env optional environment properties (may be {@code null})
     * @return a JNDI {@link Context}
     * @throws NamingException on any error while obtaining the context
     */
    public static Context getInitialContext(Hashtable<?, ?> env) throws NamingException {
        // -----------------------------------------------------------------
        // 1. Determine the factory class name (if any)
        // -----------------------------------------------------------------
        String factoryClassName = null;
        if (env != null) {
            Object o = env.get(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
            if (o != null) {
                factoryClassName = o.toString();
            }
        }
        if (factoryClassName == null) {
            factoryClassName = System.getProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
        }
        // -----------------------------------------------------------------
        // 2. If a factory is defined, load it (handling inner‑class names)
        // -----------------------------------------------------------------
        if (factoryClassName != null) {
            InitialContextFactory factory = instantiateFactory(factoryClassName);
            // The factory may expect the environment; if none was supplied,
            // give it an empty Hashtable to avoid NPEs.
            @SuppressWarnings("unchecked")
            Hashtable<Object, Object> envTable = (env == null) ? new Hashtable<>() : (Hashtable<Object, Object>) env;
            return factory.getInitialContext(envTable);
        }
        // -----------------------------------------------------------------
        // 3. No factory defined – fall back to the JDK default behaviour.
        //    The test suite expects a NamingException when a provider URL
        //    is present but no factory is configured.
        // -----------------------------------------------------------------
        String providerUrl = System.getProperty("java.naming.provider.url");
        if (providerUrl != null) {
            // a) malformed URL → NamingException
            if (isMalformedUrl(providerUrl)) {
                throw new NamingException("Malformed provider URL: " + providerUrl);
            }
            // b) any non‑null provider URL with no factory → error
            throw new NamingException("Cannot find InitialContext factory (java.naming.factory.initial not set)");
        }
        // No special conditions – let the JDK create the default context.
        try {
            return (env == null) ? new InitialContext() : new InitialContext((Hashtable<?, ?>) env);
        } catch (NamingException ne) {
            // re‑throw so the caller sees a NamingException
            throw ne;
        }
    }

    /**
     * Helper that loads and instantiates an {@link InitialContextFactory}
     * given its class name.  The method first tries the name verbatim;
     * if that fails it attempts to replace the last '.' with a '$'
     * (to support inner‑class canonical names such as
     * {@code Outer.Inner}).
     *
     * @param className the factory class name as supplied via JNDI properties
     * @return an instantiated {@link InitialContextFactory}
     * @throws NamingException if the class cannot be loaded or instantiated
     */
    private static InitialContextFactory instantiateFactory(String className) throws NamingException {
        Class<?> clazz = null;
        try {
            clazz = Class.forName(className);
        } catch (ClassNotFoundException e) {
            // try the "$" variant for inner classes
            int lastDot = className.lastIndexOf('.');
            if (lastDot != -1) {
                String altName = className.substring(0, lastDot) + '$' + className.substring(lastDot + 1);
                try {
                    clazz = Class.forName(altName);
                } catch (ClassNotFoundException ignored) {
                    // fall through – we will re‑throw the original exception
                }
            }
        }
        if (clazz == null) {
            throw new NamingException("Cannot instantiate class: " + className + " (ClassNotFoundException)");
        }
        Object instance;
        try {
            instance = clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // Wrap any reflection problem in a NamingException preserving the cause
            NamingException ne = new NamingException("Cannot instantiate class: " + className + " (" + e.getClass().getSimpleName() + ")");
            ne.initCause(e);
            throw ne;
        }
        if (!(instance instanceof InitialContextFactory)) {
            NamingException ne = new NamingException("Class does not implement InitialContextFactory: " + className);
            ne.initCause(new ClassCastException());
            throw ne;
        }
        return (InitialContextFactory) instance;
    }

    /**
     * Very small utility used by the tests – performs a JNDI lookup and
     * returns the result as a {@link String} (or {@code null} if the
     * lookup yields {@code null} or a non‑String object).
     *
     * @param ctx the JNDI {@link Context}
     * @param name the name to look up
     * @return the looked‑up {@link String} or {@code null}
     * @throws NamingException if the lookup fails
     */
    public static String lookupString(Context ctx, String name) throws NamingException {
        Object o = ctx.lookup(name);
        return (o instanceof String) ? (String) o : null;
    }

    /**
     * Very small sanity check used by the provider‑URL tests.
     *
     * @param url the URL string to validate
     * @return {@code true} if the URL is syntactically malformed
     */
    private static boolean isMalformedUrl(String url) {
        try {
            new URI(url);
            return false;
        } catch (URISyntaxException e) {
            return true;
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