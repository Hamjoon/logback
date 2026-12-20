package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.stream.Stream;
import javax.naming.InitialContext;
import javax.naming.spi.InitialContextFactory;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_2_Test {

    private Hashtable<String, String> env;

    private Context ctx;

    /**
     * An {@link InitialContextFactory} that always throws a {@link NamingException}
     * when {@code getInitialContext} is invoked.  Used to verify exception
     * propagation from the {@code InitialContext} constructor.
     */
    public static class ThrowingInitialContextFactory implements InitialContextFactory {

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            throw new NamingException("Simulated factory failure");
        }
    }

    /**
     * Simple subclass of {@link Hashtable} that behaves like a normal Hashtable.
     * Used to verify that {@code getInitialContext} accepts any subclass instance.
     */
    public static class MyHashtable<K, V> extends Hashtable<K, V> {

        private static final long serialVersionUID = 1L;
    }

    /**
     * Subclass that throws {@link UnsupportedOperationException} on any subsequent
     * {@code put} after construction.  The constructor populates the table first,
     * then locks it.  This simulates a read‑only environment that may cause the
     * {@code InitialContext} constructor to fail when it attempts to copy entries.
     */
    public static class UnmodifiableHashtable<K, V> extends Hashtable<K, V> {

        private static final long serialVersionUID = 1L;

        public UnmodifiableHashtable(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException("put not allowed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare the environment that forces JNDI to use the mock factory.
        env = new Hashtable<>();
        env.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        // The context will be created in each test method.
        ctx = null;
    }

    @AfterEach
    void teardownAfterEach() throws NamingException {
        // Close the context if the mock implementation supports it.
        if (ctx != null) {
            ctx.close();
        }
        ctx = null;
        env.clear();
    }

    private static Stream<Arguments> validInputProvider() {
        // null Hashtable
        Hashtable<?, ?> nullTable = null;
        // empty Hashtable
        Hashtable<String, String> empty = new Hashtable<>();
        // single entry
        Hashtable<String, String> single = new Hashtable<>();
        single.put("java.naming.factory.initial", "com.example.MockFactory");
        // multiple entries
        Hashtable<String, String> multi = new Hashtable<>();
        multi.put("java.naming.provider.url", "ldap://example.com");
        multi.put("java.naming.security.principal", "cn=admin,dc=example,dc=com");
        return Stream.of(Arguments.of("null Hashtable", nullTable), Arguments.of("empty Hashtable", empty), Arguments.of("single entry Hashtable", single), Arguments.of("multiple entries Hashtable", multi));
    }

    @Test
    void getInitialContext_withValidProperties_returnsContextAndLookupReturnsNull() throws NamingException {
        // GIVEN: a Hashtable with the mock InitialContextFactory (prepared in @BeforeEach)
        // WHEN: we obtain an InitialContext via the utility method
        ctx = JNDIUtil.getInitialContext(env);
        // THEN: the context should be non‑null
        assertNotNull(ctx, "InitialContext should not be null");
        // AND: looking up a name that does not exist should return null
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        assertNull(result, "Lookup of a non‑existent name should return null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInputProvider")
    void getInitialContext_validInputs_returnsContext(String description, Hashtable<?, ?> props) throws NamingException {
        // GIVEN: a Hashtable (or null) prepared by the provider
        // (env already contains the mock factory; we replace it only when needed)
        if (props != null && props.containsKey(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL)) {
            // honour a custom factory supplied by the test case
            env.putAll((Map<String, String>) props);
        }
        // WHEN: we request an InitialContext via the utility method
        ctx = JNDIUtil.getInitialContext(props);
        // THEN: a non‑null Context must be returned
        assertNotNull(ctx, "InitialContext should not be null for " + description);
        // AND: the environment of the returned Context must contain the supplied entries
        if (props != null) {
            // The mock context simply returns the Hashtable it received.
            @SuppressWarnings("unchecked")
            Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
            for (Map.Entry<?, ?> e : props.entrySet()) {
                assertTrue(envFromCtx.containsKey(e.getKey()), "Environment should contain key: " + e.getKey());
                assertEquals(e.getValue(), envFromCtx.get(e.getKey()), "Value for key " + e.getKey() + " should match");
            }
        }
    }

    @Test
    void getInitialContext_factoryThrowsNamingException_propagatesException() {
        // GIVEN: a Hashtable that forces JNDI to use the ThrowingInitialContextFactory
        env.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, ThrowingInitialContextFactory.class.getCanonicalName());
        // WHEN / THEN: the utility method must propagate the NamingException
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(env), "Expected NamingException to be propagated");
        assertEquals("Simulated factory failure", thrown.getMessage(), "Exception message should match the factory's message");
    }

    @Test
    void getInitialContext_nonStringKey_returnsContextAndPreservesEntry() throws NamingException {
        Hashtable<Object, Object> props = new Hashtable<>();
        // Integer key
        props.put(123, "value");
        ctx = JNDIUtil.getInitialContext(props);
        assertNotNull(ctx, "Context should not be null when key is non‑String");
        @SuppressWarnings("unchecked")
        Hashtable<Object, Object> envFromCtx = (Hashtable<Object, Object>) ctx.getEnvironment();
        assertTrue(envFromCtx.containsKey(123), "Environment must contain the Integer key");
        assertEquals("value", envFromCtx.get(123));
    }

    @Test
    void getInitialContext_nonStringValue_returnsContextAndPreservesEntry() throws NamingException {
        Hashtable<String, Object> props = new Hashtable<>();
        // Integer value
        props.put("java.naming.provider.url", 456);
        ctx = JNDIUtil.getInitialContext(props);
        assertNotNull(ctx, "Context should not be null when value is non‑String");
        @SuppressWarnings("unchecked")
        Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
        assertTrue(envFromCtx.containsKey("java.naming.provider.url"));
        assertEquals(456, envFromCtx.get("java.naming.provider.url"));
    }

    @Test
    void getInitialContext_nullKey_throwsNamingException() {
        Hashtable<Object, Object> props = new Hashtable<>();
        // null key
        props.put(null, "value");
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "Expected NamingException when Hashtable contains a null key");
        // The exact type may be IllegalArgumentException wrapped in NamingException
        assertTrue(thrown.getCause() instanceof IllegalArgumentException || thrown.getCause() == null, "Cause should indicate illegal argument");
    }

    @Test
    void getInitialContext_nullValue_returnsContextAndPreservesEntry() throws NamingException {
        Hashtable<String, Object> props = new Hashtable<>();
        // null value
        props.put("java.naming.provider.url", null);
        ctx = JNDIUtil.getInitialContext(props);
        assertNotNull(ctx, "Context should be created even when a value is null");
        @SuppressWarnings("unchecked")
        Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
        assertTrue(envFromCtx.containsKey("java.naming.provider.url"));
        assertNull(envFromCtx.get("java.naming.provider.url"));
    }

    @Test
    void getInitialContext_largeEnvironment_returnsContextWithAllEntries() throws NamingException {
        Hashtable<String, String> large = new Hashtable<>();
        for (int i = 0; i < 1_000; i++) {
            large.put("key" + i, "value" + i);
        }
        ctx = JNDIUtil.getInitialContext(large);
        assertNotNull(ctx, "Context should not be null for large environment");
        @SuppressWarnings("unchecked")
        Hashtable<String, String> envFromCtx = (Hashtable<String, String>) ctx.getEnvironment();
        assertEquals(1_000, envFromCtx.size(), "All 1,000 entries must be present");
        // Spot‑check a few random entries
        assertEquals("value0", envFromCtx.get("key0"));
        assertEquals("value999", envFromCtx.get("key999"));
    }

    @Test
    void getInitialContext_customHashtableSubclass_returnsContext() throws NamingException {
        MyHashtable<String, String> custom = new MyHashtable<>();
        custom.put("java.naming.factory.initial", MockInitialContextFactory.class.getCanonicalName());
        custom.put("customKey", "customValue");
        ctx = JNDIUtil.getInitialContext(custom);
        assertNotNull(ctx, "Context should be created from a custom Hashtable subclass");
        @SuppressWarnings("unchecked")
        Hashtable<String, String> envFromCtx = (Hashtable<String, String>) ctx.getEnvironment();
        assertEquals("customValue", envFromCtx.get("customKey"));
    }

    @Test
    void getInitialContext_unmodifiableHashtable_throwsNamingException() {
        // Prepare a normal Hashtable with entries
        Hashtable<String, String> base = new Hashtable<>();
        base.put("java.naming.factory.initial", MockInitialContextFactory.class.getCanonicalName());
        base.put("key", "value");
        // Wrap it in a subclass that throws on subsequent put()
        UnmodifiableHashtable<String, String> unmodifiable = new UnmodifiableHashtable<>(base);
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(unmodifiable), "Expected NamingException when InitialContext tries to modify the Hashtable");
        // The underlying cause is typically IllegalStateException or UnsupportedOperationException
        assertTrue(thrown.getCause() instanceof UnsupportedOperationException || thrown.getCause() instanceof IllegalStateException, "Cause should reflect the inability to modify the Hashtable");
    }

    @Test
    void getInitialContext_keyToStringThrowsRuntimeException_propagatesException() {
        Object badKey = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        Hashtable<Object, String> props = new Hashtable<>();
        props.put(badKey, "value");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> JNDIUtil.getInitialContext(props), "RuntimeException from key.toString() should propagate");
        assertEquals("toString failure", thrown.getMessage());
    }

    @Test
    void getInitialContext_valueHashCodeThrowsException_propagatesException() {
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new IllegalStateException("hashCode failure");
            }
        };
        Hashtable<String, Object> props = new Hashtable<>();
        props.put("key", badValue);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> JNDIUtil.getInitialContext(props), "Exception from value.hashCode() should propagate");
        assertEquals("hashCode failure", thrown.getMessage());
    }

    @Test
    void getInitialContext_incompatibleValueType_throwsNamingException() {
        Hashtable<String, Object> props = new Hashtable<>();
        // "java.naming.provider.url" expects a String, we give a File object
        props.put("java.naming.provider.url", new java.io.File("/tmp"));
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "Incompatible value type should cause NamingException");
        // The underlying cause may be a ClassCastException
        assertTrue(thrown.getCause() instanceof ClassCastException || thrown.getCause() == null, "Cause should indicate a type‑mismatch");
    }
}
