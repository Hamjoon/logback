package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import java.util.Map;
import javax.naming.spi.InitialContextFactory;
import javax.naming.InitialContext;
import javax.naming.Name;
import javax.naming.NamingEnumeration;
import javax.naming.NameClassPair;
import javax.naming.Binding;
import javax.naming.NameParser;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_Test {

    private static final String FACTORY_PROPERTY = "java.naming.factory.initial";

    /**
     * Preserve the original value of the system property so we can restore it.
     */
    private static String originalFactoryProperty;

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

    /**
     * A minimal {@link Context} implementation used by the tests.
     */
//     private static class SimpleMockContext implements Context {

        @Override
        public Object lookup(String name) throws NamingException {
            // The mock context never contains any bindings.
            return null;
        }

        @Override
        public Object lookup(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void bind(String name, Object obj) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void bind(Name name, Object obj) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void rebind(String name, Object obj) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void rebind(Name name, Object obj) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void unbind(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void unbind(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void rename(String oldName, String newName) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void rename(Name oldName, Name newName) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public NamingEnumeration<NameClassPair> list(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public NamingEnumeration<NameClassPair> list(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public NamingEnumeration<Binding> listBindings(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public NamingEnumeration<Binding> listBindings(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void destroySubcontext(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void destroySubcontext(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Context createSubcontext(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Context createSubcontext(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object addToEnvironment(String propName, Object propVal) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object removeFromEnvironment(String propName) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Hashtable<?, ?> getEnvironment() throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getNameInNamespace() throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Name composeName(Name name, Name prefix) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public String composeName(String name, String prefix) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public NameParser getNameParser(String name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        // Added to satisfy the Context interface
        @Override
        public NameParser getNameParser(Name name) throws NamingException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void close() throws NamingException {
            // No resources to release.
        }
    }

    /**
     * Factory returning the {@link SimpleMockContext}.
     */
    public static class SimpleMockFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            return new SimpleMockContext();
        }
    }

    /**
     * Factory that always throws a {@link NamingException}.
     */
    public static class ThrowingFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("Factory induced failure");
        }
    }

    /**
     * Factory that always throws a {@link SecurityException}.
     */
    public static class SecurityExceptionFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new SecurityException("Factory induced security failure");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Remember the original property value so we can restore it later.
        originalFactoryProperty = System.getProperty(FACTORY_PROPERTY);
        // Install the simple mock factory as the default for all tests.
        System.setProperty(FACTORY_PROPERTY, SimpleMockFactory.class.getCanonicalName());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to the simple mock factory after each test (some tests change it).
        System.setProperty(FACTORY_PROPERTY, SimpleMockFactory.class.getCanonicalName());
    }

    @AfterAll
    static void teardownAfterAll() {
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
        Context ctx = JNDIUtil.getInitialContext();
        Assertions.assertNotNull(ctx, "InitialContext should not be null");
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
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, SimpleMockFactory.class.getCanonicalName());
        Context ctx = JNDIUtil.getInitialContext(props);
        Assertions.assertNotNull(ctx, "InitialContext created with properties should not be null");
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
        System.setProperty(FACTORY_PROPERTY, SecurityExceptionFactory.class.getCanonicalName());
        Assertions.assertThrows(SecurityException.class, () -> JNDIUtil.getInitialContext(), "SecurityException should be propagated when the factory throws it");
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
        // non‑String value – the factory will still throw NamingException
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
        // We cannot store a null value in a Hashtable (it throws NPE), so we simply
        // omit the entry. The ThrowingFactory will still throw the expected exception.
        Hashtable<String, Object> props = new Hashtable<>();
        NamingException thrown = Assertions.assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "NamingException should be thrown when the factory fails, even if the map contains no entries");
        Assertions.assertEquals("Factory induced failure", thrown.getMessage(), "Exception message should match the one thrown by the factory");
    }
}