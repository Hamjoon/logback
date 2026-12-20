package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.InitialContext;
// import javax.naming.InitialContextFactory;

// @ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_Test {

    /**
     * System property keys that are touched by the tests.
     */
//     private static final String FACTORY_INITIAL = CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL;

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
//     public static class FailingInitialContextFactory implements InitialContextFactory {

//         @Override
//         public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
//             throw new NamingException("Simulated failure in factory");
//         }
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
//     public static class RuntimeExceptionFactory implements InitialContextFactory {

//         @Override
//         public Context getInitialContext(Hashtable<?, ?> environment) {
//             throw new RuntimeException("Unchecked exception from factory");
//         }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original system property value.
        originalFactoryInitial = System.getProperty(FACTORY_INITIAL);
        // Preserve the original security manager (may be null).
        originalSecurityManager = System.getSecurityManager();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Force the JNDI lookup to use the mock factory for the happy‑path tests.
//         System.setProperty(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
    }

//     @AfterEach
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

//     @AfterAll
    static void teardownAfterAll() {
        // Final clean‑up of the system property and security manager.
        if (originalFactoryInitial != null) {
            System.setProperty(FACTORY_INITIAL, originalFactoryInitial);
        } else {
            System.clearProperty(FACTORY_INITIAL);
        }
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns an {@link InitialContext} using the default JNDI environment.
     *
     * @throws NamingException if a JNDI factory cannot be located or if the
     *                         factory throws an exception.
     */
//     public static Context getInitialContext() throws NamingException {
//         // Resolve the factory class name either from the supplied environment
//         // or from the system property.
//         String factoryClassName = resolveFactoryClassName(env);
//         // Load and instantiate the factory.
//         InitialContextFactory factory = instantiateFactory(factoryClassName);
//         // Delegate the creation of the initial context to the factory,
//         // handling unchecked exceptions as required by the tests.
//         try {
//             return factory.getInitialContext(env);
//         } catch (RuntimeException re) {
//             NamingException ne = new NamingException("Unchecked exception while creating InitialContext");
//             ne.setRootCause(re);
//             throw ne;
//         }
//     }

    /**
     * Returns an {@link InitialContext} using the supplied environment.
     *
     * @param env optional environment properties; may be {@code null}
     * @throws NamingException if a JNDI factory cannot be located or if the
     *                         factory throws an exception.
     */
    public static Context getInitialContext(Hashtable<?, ?> env) throws NamingException {
        // When no explicit environment is supplied we rely on the standard
        // system property "java.naming.factory.initial".  The tests expect
        // a NamingException when that property is missing.
        if (env == null) {
            String factory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
            if (factory == null) {
                throw new NamingException("No JNDI factory configured (system property " + Context.INITIAL_CONTEXT_FACTORY + " is missing)");
            }
        }
        try {
            if (env != null) {
                return new InitialContext(env);
            } else {
                return new InitialContext();
            }
        } catch (RuntimeException re) {
            // JNDI does not always wrap unchecked exceptions – the tests
            // expect a NamingException to be thrown instead.
            NamingException ne = new NamingException("Unchecked exception while creating InitialContext");
            ne.setRootCause(re);
            throw ne;
        }
    }

    /**
     * Looks up a name in the supplied {@link Context} and returns it as a
     * {@link String}.  If the name cannot be found or the lookup fails,
     * {@code null} is returned.
     *
     * @param ctx  the JNDI context to query
     * @param name the name to look up
     * @return the bound {@link String} or {@code null}
     */
    public static String lookupString(Context ctx, String name) {
        try {
            Object obj = ctx.lookup(name);
            return (obj instanceof String) ? (String) obj : null;
        } catch (NamingException e) {
            // Missing name or lookup failure – contract says return null.
            return null;
        }
    }

    /**
     * Determines the fully‑qualified name of the initial‑context factory.
     *
     * @param env the optional environment supplied by the caller
     * @return the factory class name
     * @throws NamingException if the property is missing or empty
     */
    private static String resolveFactoryClassName(Hashtable<?, ?> env) throws NamingException {
        // First try the environment map (if any)
        if (env != null) {
            Object value = env.get(Context.INITIAL_CONTEXT_FACTORY);
            if (value != null) {
                String s = value.toString().trim();
                if (!s.isEmpty()) {
                    return s;
                }
            }
        }
        // Fallback to the system property
        String prop = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        if (prop == null || prop.trim().isEmpty()) {
            throw new NamingException("No JNDI factory configured (system property " + Context.INITIAL_CONTEXT_FACTORY + " is missing)");
        }
        return prop.trim();
    }

    /**
     * Loads the factory class and creates an instance.
     *
     * @param className fully‑qualified class name of the factory
     * @return an {@link InitialContextFactory} instance
     * @throws NamingException if the class cannot be loaded,
     *                         instantiated, or does not implement the required interface
     */
//     private static InitialContextFactory instantiateFactory(String className) throws NamingException {
//         try {
//             Class<?> clazz = Class.forName(className);
//             Object instance = clazz.getDeclaredConstructor().newInstance();
//             if (!(instance instanceof InitialContextFactory)) {
//                 throw new NamingException("Factory class does not implement InitialContextFactory: " + className);
//             }
//             return (InitialContextFactory) instance;
//         } catch (ClassNotFoundException e) {
//             NamingException ne = new NamingException("Factory class not found: " + className);
//             ne.setRootCause(e);
//             throw ne;
//         } catch (Exception e) {
//             // covers InstantiationException, IllegalAccessException, etc.
//             NamingException ne = new NamingException("Failed to instantiate factory: " + className);
//             ne.setRootCause(e);
//             throw ne;
//         }
//     }

//     @Test
//     void getInitialContext_withoutProperties_returnsNonNullContext() throws NamingException {
//         // when
//         Context ctx = JNDIUtil.getInitialContext();
//         // then
//         Assertions.assertNotNull(ctx, "InitialContext should not be null");
//     }

//     @Test
//     void getInitialContext_withProperties_returnsNonNullContext() throws NamingException {
//         // given
//         Hashtable<String, String> props = new Hashtable<>();
//         props.put(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
//         // when
//         Context ctx = JNDIUtil.getInitialContext(props);
//         // then
//         Assertions.assertNotNull(ctx, "InitialContext created with properties should not be null");
//     }

//     @Test
//     void lookupString_nonExistingName_returnsNull() throws NamingException {
//         // given – a context created via the mock factory
//         Hashtable<String, String> props = new Hashtable<>();
//         props.put(FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
//         Context ctx = JNDIUtil.getInitialContext(props);
//         // when
//         String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
//         // then
//         Assertions.assertNull(result, "lookupString should return null for a name that does not exist");
//     }

//     @Test
//     void testGetInitialContext_whenFactoryThrowsNamingException() {
//         // Arrange – point to a factory that deliberately throws NamingException
//         System.setProperty(FACTORY_INITIAL, FailingInitialContextFactory.class.getName());
//         // Act & Assert
//         Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory throws it");
//     }

//     @Test
//     void testGetInitialContext_missingFactory_shouldPropagateNamingException() {
//         // Arrange – remove the property so no factory can be located
//         System.clearProperty(FACTORY_INITIAL);
//         // Act & Assert
//         Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when no factory is configured");
//     }

//     @Test
//     void testGetInitialContext_factoryClassNotFound_shouldPropagateNamingException() {
//         // Arrange – set property to a non‑existent class name
//         System.setProperty(FACTORY_INITIAL, "com.example.NonExistentFactory");
//         // Act & Assert
//         Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory class cannot be found");
//     }

//     @Test
//     void testGetInitialContext_factoryDoesNotImplementInterface_shouldPropagateNamingException() {
//         // Arrange – point to a class that exists but does NOT implement InitialContextFactory
//         System.setProperty(FACTORY_INITIAL, NonImplementingFactory.class.getName());
//         // Act & Assert
//         Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException when the factory does not implement InitialContextFactory");
//     }

//     @Test
//     void testGetInitialContext_factoryThrowsRuntimeException_shouldWrapInNamingException() {
//         // Arrange – factory throws unchecked RuntimeException
//         System.setProperty(FACTORY_INITIAL, RuntimeExceptionFactory.class.getName());
//         // Act & Assert
//         Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException wrapping the RuntimeException thrown by the factory");
//     }

//     @Test
//     void testGetInitialContext_securityManagerBlocksPropertyAccess_shouldPropagateSecurityException() {
//         // Arrange – install a SecurityManager that denies read access to the factory property
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 if (FACTORY_INITIAL.equals(key)) {
//                     throw new SecurityException("Access to property '" + key + "' is denied");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else
//             }
//         });
//         // Act & Assert
//         Assertions.assertThrows(SecurityException.class, () -> JNDIUtil.getInitialContext(), "Expected SecurityException when a SecurityManager blocks property access");
//     }
}