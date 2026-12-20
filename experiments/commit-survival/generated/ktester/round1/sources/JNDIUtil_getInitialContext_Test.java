package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import java.util.Map;
import javax.naming.spi.InitialContextFactory;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_Test {

    private static final String FACTORY_PROPERTY = "java.naming.factory.initial";

    /**
     * Preserve the original value of the system property so we can restore it.
     */
    private static String originalFactoryProperty;

    /**
     * A simple {@link InitialContextFactory} that always throws a
     * {@link NamingException}. Used to verify that {@code JNDIUtil} propagates
     * the exception rather than swallowing it.
     */
    public static class ThrowingFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("Factory induced failure");
        }
    }

    /**
     * A {@link SecurityManager} that denies every permission check by throwing
     * {@link SecurityException}. This allows us to simulate a security‑manager
     * restriction without needing a real security policy file.
     */
    public static class DenyingSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(java.security.Permission perm) {
            throw new SecurityException("All permissions denied by test SecurityManager");
        }

        // The JDK also calls the overloaded method with a context; delegate to the
        // single‑argument version for simplicity.
        @Override
        public void checkPermission(java.security.Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Install the mock InitialContextFactory so that JNDIUtil.getInitialContext()
        // creates a MockContext instead of trying to contact a real JNDI server.
        System.setProperty(FACTORY_PROPERTY, MockInitialContextFactory.class.getCanonicalName());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure that any test‑specific factory replacement is cleared.
        System.setProperty(FACTORY_PROPERTY, MockInitialContextFactory.class.getCanonicalName());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original property value (or clear it if it was not set).
        if (originalFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, originalFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
    }

    /**
     * Verify that the no‑arg {@code getInitialContext()} returns a non‑null
     * {@link Context} and that {@link JNDIUtil#lookupString(Context, String)}
     * behaves correctly when the name does not exist (it should return {@code null}
     * rather than throwing an exception).
     */
    @Test
    void getInitialContext_returnsMockContext_andLookupStringReturnsNull() throws NamingException {
        // when
        Context ctx = JNDIUtil.getInitialContext();
        // then
        Assertions.assertNotNull(ctx, "InitialContext should not be null");
        // lookup a name that is not bound in the mock context
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        Assertions.assertNull(result, "lookupString should return null for a name that is not bound in the mock context");
    }

    /**
     * Ensure that the security check for JNDI names works as expected.
     * The method should throw a {@link NamingException} when the name does not
     * start with the required {@code java:} namespace.
     */
    @Test
    void jndiNameSecurityCheck_rejectsInvalidNamespace() {
        String invalidName = "ldap://example.com/resource";
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.jndiNameSecurityCheck(invalidName), "jndiNameSecurityCheck should reject names not starting with the java namespace");
        Assertions.assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "Exception message should start with the restriction message");
    }

    /**
     * Verify that the overloaded version {@code getInitialContext(Hashtable)} works
     * with explicit environment properties. This mirrors the behaviour exercised in
     * the original {@code JNDIUtilTest}.
     */
    @Test
    void getInitialContext_withProperties_returnsMockContext() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        Context ctx = JNDIUtil.getInitialContext(props);
        Assertions.assertNotNull(ctx, "InitialContext created with properties should not be null");
        // The mock context does not contain any bindings, so lookup should return null.
        String value = JNDIUtil.lookupString(ctx, "java:comp:/nonexistent");
        Assertions.assertNull(value, "Lookup on a non‑existent name should return null");
    }

    /**
     * Simulate a failure in the {@link InitialContext} constructor by installing a
     * factory that always throws {@link NamingException}. The method should
     * propagate the exception unchanged.
     */
    @Test
    void getInitialContext_noArgs_propagatesNamingExceptionFromFactory() {
        // Install a factory that throws NamingException on any call.
        System.setProperty(FACTORY_PROPERTY, ThrowingFactory.class.getCanonicalName());
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(), "Expected NamingException to be propagated when the factory fails");
        Assertions.assertEquals("Factory induced failure", thrown.getMessage(), "Exception message should match the one thrown by the factory");
    }

    /**
     * Verify that a {@link SecurityException} thrown by the JNDI provider (simulated
     * via a restrictive {@link SecurityManager}) is propagated by
     * {@code getInitialContext()}.
     */
    @Test
    void getInitialContext_noArgs_propagatesSecurityException() {
        // Install a SecurityManager that denies all permission checks.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new DenyingSecurityManager());
        try {
            Assertions.assertThrows(SecurityException.class, () -> JNDIUtil.getInitialContext(), "SecurityException should be propagated when a SecurityManager blocks context creation");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects.
            System.setSecurityManager(original);
        }
    }

    /**
     * Passing {@code null} as the environment Hashtable should behave like the
     * default (no‑arg) call and return a valid {@link Context}.
     */
    @Test
    void getInitialContext_withProperties_nullHashtable_returnsContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext((Hashtable<?, ?>) null);
        Assertions.assertNotNull(ctx, "Context should be created even when null Hashtable is supplied");
    }

    /**
     * Passing an empty Hashtable should also result in a valid {@link Context}.
     */
    @Test
    void getInitialContext_withProperties_emptyHashtable_returnsContext() throws NamingException {
        Hashtable<Object, Object> empty = new Hashtable<>();
        Context ctx = JNDIUtil.getInitialContext(empty);
        Assertions.assertNotNull(ctx, "Context should be created with an empty Hashtable");
    }

    /**
     * Provide a Hashtable whose keys are not {@link String} instances (e.g.,
     * {@link Integer} and {@link Boolean}). The method should forward the map
     * unchanged to the factory and still obtain a {@link Context}.
     */
    @Test
    void getInitialContext_withProperties_unusualKeyTypes_returnsContext() throws NamingException {
        Hashtable<Object, Object> unusual = new Hashtable<>();
        unusual.put(123, "numericKey");
        unusual.put(Boolean.TRUE, "booleanKey");
        Context ctx = JNDIUtil.getInitialContext(unusual);
        Assertions.assertNotNull(ctx, "Context should be created even when Hashtable has non‑String keys");
    }

    /**
     * Simulate a failure when the supplied properties contain an invalid URL.
     * The custom {@link ThrowingFactory} throws a {@link NamingException}
     * for any environment that contains the key {@code java.naming.provider.url}.
     */
    @Test
    void getInitialContext_withProperties_invalidProviderUrl_propagatesNamingException() {
        System.setProperty(FACTORY_PROPERTY, ThrowingFactory.class.getCanonicalName());
        Hashtable<String, String> props = new Hashtable<>();
        props.put("java.naming.provider.url", "invalid://url");
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "NamingException should be propagated when the factory rejects the environment");
        Assertions.assertEquals("Factory induced failure", thrown.getMessage(), "Exception message should match the one thrown by the factory");
    }

    /**
     * Pass a Hashtable where a JNDI property value is of an unexpected type
     * (e.g., {@link Integer}). The factory validates the value type and throws
     * {@link NamingException}.
     */
    @Test
    void getInitialContext_withProperties_nonStringValue_propagatesNamingException() {
        System.setProperty(FACTORY_PROPERTY, ThrowingFactory.class.getCanonicalName());
        Hashtable<String, Object> props = new Hashtable<>();
        // non‑String value
        props.put("java.naming.provider.url", 12345);
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "NamingException should be thrown for non‑String property values");
        Assertions.assertEquals("Factory induced failure", thrown.getMessage(), "Exception message should match the one thrown by the factory");
    }

    /**
     * Provide a Hashtable with a {@code null} value for a required JNDI property.
     * The factory treats this as an invalid environment and throws
     * {@link NamingException}.
     */
    @Test
    void getInitialContext_withProperties_nullValue_propagatesNamingException() {
        System.setProperty(FACTORY_PROPERTY, ThrowingFactory.class.getCanonicalName());
        Hashtable<String, Object> props = new Hashtable<>();
        // explicit null value
        props.put("java.naming.provider.url", null);
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "NamingException should be thrown when a required property has a null value");
        Assertions.assertEquals("Factory induced failure", thrown.getMessage(), "Exception message should match the one thrown by the factory");
    }
}
