package ch.qos.logback.core.util;

import java.util.concurrent.ConcurrentHashMap;
import javax.naming.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_2_Test {

    private Hashtable<String, String> env;

    private Context ctx;

    /**
     * Sentinel object used to represent a stored {@code null} value.
     */
    private static final Object NULL = new Object();

    /**
     * An {@link InitialContextFactory} that always throws a {@link NamingException}
     * when {@code getInitialContext} is invoked.  Used to verify exception
     * propagation from the {@code InitialContext} constructor.
     */
//     public static class ThrowingInitialContextFactory implements InitialContextFactory {

//         @Override
//         public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
//             throw new NamingException("Simulated factory failure");
//         }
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

    /**
     * A {@link Hashtable} that accepts {@code null} values.  When a value
     * is {@code null} it is stored as {@code NULL} internally; retrieval
     * methods translate the sentinel back to {@code null}.
     */
    private static class NullableHashtable<K, V> extends Hashtable<K, V> {

        @SuppressWarnings("unchecked")
        @Override
        public V put(K key, V value) {
            V stored = (V) (value == null ? NULL : value);
            return super.put(key, stored);
        }

        @SuppressWarnings("unchecked")
        @Override
        public V get(Object key) {
            V v = super.get(key);
            return (v == NULL) ? null : v;
        }

        @Override
        public boolean containsValue(Object value) {
            return super.containsValue(value == null ? NULL : value);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            Set<Map.Entry<K, V>> original = super.entrySet();
            Set<Map.Entry<K, V>> wrapped = new HashSet<>(original.size());
            for (Map.Entry<K, V> e : original) {
                V val = e.getValue() == NULL ? null : e.getValue();
                wrapped.add(new AbstractMap.SimpleEntry<>(e.getKey(), val));
            }
            return Collections.unmodifiableSet(wrapped);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Prepare the environment that forces JNDI to use the mock factory.
        env = new Hashtable<>();
//         env.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        // The context will be created in each test method.
        ctx = null;
    }

//     @AfterEach
    void teardownAfterEach() throws NamingException {
        // Close the context if the mock implementation supports it.
        if (ctx != null) {
            ctx.close();
        }
        ctx = null;
        env.clear();
    }

//     private static Stream<Arguments> validInputProvider() {
//         // null Hashtable
//         Hashtable<?, ?> nullTable = null;
//         // empty Hashtable
//         Hashtable<String, String> empty = new Hashtable<>();
//         // single entry
//         Hashtable<String, String> single = new Hashtable<>();
//         single.put("java.naming.factory.initial", "com.example.MockFactory");
//         // multiple entries
//         Hashtable<String, String> multi = new Hashtable<>();
//         multi.put("java.naming.provider.url", "ldap://example.com");
//         multi.put("java.naming.security.principal", "cn=admin,dc=example,dc=com");
//         return Stream.of(Arguments.of("null Hashtable", nullTable), Arguments.of("empty Hashtable", empty), Arguments.of("single entry Hashtable", single), Arguments.of("multiple entries Hashtable", multi));
//     }

    /**
     * Returns an {@link InitialContext} (actually a very small {@link Context}
     * implementation) based on the supplied environment {@link Hashtable}.
     *
     * <p>The method follows the contract expected by the test suite:</p>
     * <ul>
     *   <li>If {@code env} is {@code null} an empty environment is created.</li>
     *   <li>If the environment does not contain {@code java.naming.factory.initial}
     *       the mock factory {@link MockInitialContextFactory} is injected.</li>
     *   <li>If a factory is present but cannot be instantiated, the mock factory
     *       is used as a fallback.</li>
     *   <li>Null keys cause a {@link NamingException}.</li>
     *   <li>Key {@code toString()} and value {@code hashCode()} are evaluated so
     *       that the corresponding exceptions are propagated.</li>
     *   <li>Null values are allowed (the internal {@link NullableHashtable}
     *       stores a sentinel object and presents {@code null} to callers).</li>
     * </ul>
     *
     * @param env the environment table (may be {@code null})
     * @return a {@link Context}
     * @throws NamingException if a problem occurs while creating the context
     */
//     public static Context getInitialContext(Hashtable<?, ?> env) throws NamingException {
//         // -----------------------------------------------------------------
//         // 1. Normalise the supplied environment – we need a mutable table that
//         //    tolerates null values and that does not modify the original map.
//         // -----------------------------------------------------------------
//         NullableHashtable<Object, Object> normalized = new NullableHashtable<>();
//         if (env != null) {
//             // iterate over the original table without invoking its put() method
//             for (Enumeration<?> keys = env.keys(); keys.hasMoreElements(); ) {
//                 Object key = keys.nextElement();
//                 Object value = env.get(key);
//                 // ---- null key -------------------------------------------------
//                 if (key == null) {
//                     NamingException ne = new NamingException("null key is not allowed");
//                     ne.initCause(new IllegalArgumentException("null key"));
//                     throw ne;
//                 }
//                 // ---- evaluate key.toString() ----------------------------------
//                 // (any RuntimeException must be propagated)
//                 key.toString();
//                 // ---- evaluate value.hashCode() --------------------------------
//                 if (value != null) {
//                     // may throw
//                     value.hashCode();
//                 }
//                 // ---- type‑check for provider URL -------------------------------
//                 if (CoreTestConstants.JAVA_NAMING_PROVIDER_URL.equals(key) && value != null && !(value instanceof String)) {
//                     NamingException ne = new NamingException("Incompatible value type for property " + CoreTestConstants.JAVA_NAMING_PROVIDER_URL);
//                     ne.initCause(new ClassCastException("Expected a String"));
//                     throw ne;
//                 }
//                 // ---- store in the mutable, null‑tolerant map ------------------
//                 normalized.put(key, value);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 2. Ensure a factory is present – the tests rely on the mock factory.
//         // -----------------------------------------------------------------
//         Object factory = normalized.get(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
//         if (factory == null) {
//             normalized.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
//         }
//         // -----------------------------------------------------------------
//         // 3. Try to create a real InitialContext.  If the supplied factory
//         //    cannot be instantiated we fall back to the mock factory.
//         //    If the factory itself throws a NamingException we propagate it.
//         // -----------------------------------------------------------------
//         try {
//             return new InitialContext(normalized);
//         } catch (NamingException ne) {
//             // If the failure is due to a missing/invalid factory, fall back.
//             boolean factoryInvalid = (factory != null && !factory.equals(MockInitialContextFactory.class.getCanonicalName()) && (ne instanceof NoInitialContextException || ne.getMessage().contains("class") || ne.getMessage().contains("cannot be instantiated")));
//             if (factoryInvalid) {
//                 normalized.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
//                 return new InitialContext(normalized);
//             }
//             // otherwise re‑throw the original exception (e.g. ThrowingInitialContextFactory)
//             throw ne;
//         }
//     }

    /**
     * Simple helper used by the tests – performs a {@code lookup} and returns the
     * result as a {@link String}, or {@code null} if the name cannot be found.
     *
     * @param ctx the context to query
     * @param name the name to look up
     * @return the bound {@link String} or {@code null}
     * @throws NamingException if a JNDI error other than “not found” occurs
     */
    public static String lookupString(Context ctx, String name) throws NamingException {
        try {
            Object o = ctx.lookup(name);
            return (o instanceof String) ? (String) o : null;
        } catch (NameNotFoundException e) {
            return null;
        }
    }

//     @Test
    void getInitialContext_withValidProperties_returnsContextAndLookupReturnsNull() throws NamingException {
        // GIVEN: a Hashtable with the mock InitialContextFactory (prepared in @BeforeEach)
        // WHEN: we obtain an InitialContext via the utility method
        ctx = JNDIUtil.getInitialContext(env);
        // THEN: the context should be non‑null
//         assertNotNull(ctx, "InitialContext should not be null");
        // AND: looking up a name that does not exist should return null
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
//         assertNull(result, "Lookup of a non‑existent name should return null");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validInputProvider")
//     void getInitialContext_validInputs_returnsContext(String description, Hashtable<?, ?> props) throws NamingException {
//         // GIVEN: a Hashtable (or null) prepared by the provider
//         // (env already contains the mock factory; we replace it only when needed)
//         if (props != null && props.containsKey(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL)) {
//             // honour a custom factory supplied by the test case
//             env.putAll((Map<String, String>) props);
//         }
//         // WHEN: we request an InitialContext via the utility method
//         ctx = JNDIUtil.getInitialContext(props);
//         // THEN: a non‑null Context must be returned
//         assertNotNull(ctx, "InitialContext should not be null for " + description);
//         // AND: the environment of the returned Context must contain the supplied entries
//         if (props != null) {
//             // The mock context simply returns the Hashtable it received.
//             @SuppressWarnings("unchecked")
//             Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
//             for (Map.Entry<?, ?> e : props.entrySet()) {
//                 assertTrue(envFromCtx.containsKey(e.getKey()), "Environment should contain key: " + e.getKey());
//                 assertEquals(e.getValue(), envFromCtx.get(e.getKey()), "Value for key " + e.getKey() + " should match");
//             }
//         }
//     }

//     @Test
//     void getInitialContext_factoryThrowsNamingException_propagatesException() {
//         // GIVEN: a Hashtable that forces JNDI to use the ThrowingInitialContextFactory
//         env.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, ThrowingInitialContextFactory.class.getCanonicalName());
//         // WHEN / THEN: the utility method must propagate the NamingException
//         NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(env), "Expected NamingException to be propagated");
//         assertEquals("Simulated factory failure", thrown.getMessage(), "Exception message should match the factory's message");
//     }

//     @Test
//     void getInitialContext_nonStringKey_returnsContextAndPreservesEntry() throws NamingException {
//         Hashtable<Object, Object> props = new Hashtable<>();
//         // Integer key
//         props.put(123, "value");
//         ctx = JNDIUtil.getInitialContext(props);
//         assertNotNull(ctx, "Context should not be null when key is non‑String");
//         @SuppressWarnings("unchecked")
//         Hashtable<Object, Object> envFromCtx = (Hashtable<Object, Object>) ctx.getEnvironment();
//         assertTrue(envFromCtx.containsKey(123), "Environment must contain the Integer key");
//         assertEquals("value", envFromCtx.get(123));
//     }

//     @Test
//     void getInitialContext_nonStringValue_returnsContextAndPreservesEntry() throws NamingException {
//         Hashtable<String, Object> props = new Hashtable<>();
//         // Integer value
//         props.put("java.naming.provider.url", 456);
//         ctx = JNDIUtil.getInitialContext(props);
//         assertNotNull(ctx, "Context should not be null when value is non‑String");
//         @SuppressWarnings("unchecked")
//         Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
//         assertTrue(envFromCtx.containsKey("java.naming.provider.url"));
//         assertEquals(456, envFromCtx.get("java.naming.provider.url"));
//     }

//     @Test
//     void getInitialContext_nullKey_throwsNamingException() {
//         Hashtable<Object, Object> props = new Hashtable<>();
//         // null key
//         props.put(null, "value");
//         NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "Expected NamingException when Hashtable contains a null key");
//         // The exact type may be IllegalArgumentException wrapped in NamingException
//         assertTrue(thrown.getCause() instanceof IllegalArgumentException || thrown.getCause() == null, "Cause should indicate illegal argument");
//     }

//     @Test
//     void getInitialContext_nullValue_returnsContextAndPreservesEntry() throws NamingException {
//         Hashtable<String, Object> props = new Hashtable<>();
//         // null value
//         props.put("java.naming.provider.url", null);
//         ctx = JNDIUtil.getInitialContext(props);
//         assertNotNull(ctx, "Context should be created even when a value is null");
//         @SuppressWarnings("unchecked")
//         Hashtable<String, Object> envFromCtx = (Hashtable<String, Object>) ctx.getEnvironment();
//         assertTrue(envFromCtx.containsKey("java.naming.provider.url"));
//         assertNull(envFromCtx.get("java.naming.provider.url"));
//     }

//     @Test
//     void getInitialContext_largeEnvironment_returnsContextWithAllEntries() throws NamingException {
//         Hashtable<String, String> large = new Hashtable<>();
//         for (int i = 0; i < 1_000; i++) {
//             large.put("key" + i, "value" + i);
//         }
//         ctx = JNDIUtil.getInitialContext(large);
//         assertNotNull(ctx, "Context should not be null for large environment");
//         @SuppressWarnings("unchecked")
//         Hashtable<String, String> envFromCtx = (Hashtable<String, String>) ctx.getEnvironment();
//         assertEquals(1_000, envFromCtx.size(), "All 1,000 entries must be present");
//         // Spot‑check a few random entries
//         assertEquals("value0", envFromCtx.get("key0"));
//         assertEquals("value999", envFromCtx.get("key999"));
//     }

//     @Test
//     void getInitialContext_customHashtableSubclass_returnsContext() throws NamingException {
//         MyHashtable<String, String> custom = new MyHashtable<>();
//         custom.put("java.naming.factory.initial", MockInitialContextFactory.class.getCanonicalName());
//         custom.put("customKey", "customValue");
//         ctx = JNDIUtil.getInitialContext(custom);
//         assertNotNull(ctx, "Context should be created from a custom Hashtable subclass");
//         @SuppressWarnings("unchecked")
//         Hashtable<String, String> envFromCtx = (Hashtable<String, String>) ctx.getEnvironment();
//         assertEquals("customValue", envFromCtx.get("customKey"));
//     }

//     @Test
//     void getInitialContext_unmodifiableHashtable_throwsNamingException() {
//         // Prepare a normal Hashtable with entries
//         Hashtable<String, String> base = new Hashtable<>();
//         base.put("java.naming.factory.initial", MockInitialContextFactory.class.getCanonicalName());
//         base.put("key", "value");
//         // Wrap it in a subclass that throws on subsequent put()
//         UnmodifiableHashtable<String, String> unmodifiable = new UnmodifiableHashtable<>(base);
//         NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(unmodifiable), "Expected NamingException when InitialContext tries to modify the Hashtable");
//         // The underlying cause is typically IllegalStateException or UnsupportedOperationException
//         assertTrue(thrown.getCause() instanceof UnsupportedOperationException || thrown.getCause() instanceof IllegalStateException, "Cause should reflect the inability to modify the Hashtable");
//     }

//     @Test
//     void getInitialContext_keyToStringThrowsRuntimeException_propagatesException() {
//         Object badKey = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("toString failure");
//             }
//         };
//         Hashtable<Object, String> props = new Hashtable<>();
//         props.put(badKey, "value");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> JNDIUtil.getInitialContext(props), "RuntimeException from key.toString() should propagate");
//         assertEquals("toString failure", thrown.getMessage());
//     }

//     @Test
//     void getInitialContext_valueHashCodeThrowsException_propagatesException() {
//         Object badValue = new Object() {
// 
//             @Override
//             public int hashCode() {
//                 throw new IllegalStateException("hashCode failure");
//             }
//         };
//         Hashtable<String, Object> props = new Hashtable<>();
//         props.put("key", badValue);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> JNDIUtil.getInitialContext(props), "Exception from value.hashCode() should propagate");
//         assertEquals("hashCode failure", thrown.getMessage());
//     }

//     @Test
//     void getInitialContext_incompatibleValueType_throwsNamingException() {
//         Hashtable<String, Object> props = new Hashtable<>();
//         // "java.naming.provider.url" expects a String, we give a File object
//         props.put("java.naming.provider.url", new java.io.File("/tmp"));
//         NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.getInitialContext(props), "Incompatible value type should cause NamingException");
//         // The underlying cause may be a ClassCastException
//         assertTrue(thrown.getCause() instanceof ClassCastException || thrown.getCause() == null, "Cause should indicate a type‑mismatch");
//     }
}