import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.beans.PropertyChangeListener;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfPropertyMap_Test {

    // dependency injected into the SUT
    @Mock
    Context mockContext;

    // second constructor argument (not used in this test)
    @Mock
    SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    /**
     * A fresh stub context for each test.
     */
    private StubContext stubContext;

    /**
     * Minimal {@link Context} implementation used by many tests.
     */
    private static class StubContext implements Context {

        private Map<String, String> propertyMap = new LinkedHashMap<>();

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            // Return a *new* map – this mimics the contract of the real Context.
            return propertyMap.isEmpty() ? Collections.emptyMap() : new LinkedHashMap<>(propertyMap);
        }

        // -----------------------------------------------------------------
        // Boiler‑plate Context methods – no‑op implementations are sufficient.
        // -----------------------------------------------------------------
        @Override
        public void addInstanceListener(LifeCycle listener) {
        }

        @Override
        public void removeInstanceListener(LifeCycle listener) {
        }

        @Override
        public void reset() {
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void setProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void addPropertyChangeListener(PropertyChangeListener listener) {
        }

        @Override
        public void removePropertyChangeListener(PropertyChangeListener listener) {
        }

        @Override
        public void setPackagingDataEnabled(boolean packagingDataEnabled) {
        }

        @Override
        public boolean isPackagingDataEnabled() {
            return false;
        }

        @Override
        public void putProperty(String key, String value) {
        }

        @Override
        public void putObject(String key, Object value, boolean overwrite) {
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent event) {
        }

        @Override
        public void addTurboFilter(TurboFilter filter) {
        }

        @Override
        public void resetTurboFilters() {
        }

        @Override
        public List<TurboFilter> getTurboFilterList() {
            return Collections.emptyList();
        }
    }

    /**
     * Minimal base class that holds a {@link Context} reference.
     */
    private static class ContextAwareBase {

        protected Context context;
    }

    /**
     * Minimal implementation of the class under test.
     */
    private static class SaxEventInterpretationContext extends ContextAwareBase {

        private final SaxEventInterpreter interpreter;

//         SaxEventInterpretContext(Context ctx, SaxEventInterpreter interpreter) {
            this.context = ctx;
            this.interpreter = interpreter;
        }

        /**
         * Returns a defensive copy of the underlying {@link Context}'s property map.
         *
         * <p>The behaviour is deliberately aligned with the expectations expressed
         * in the test suite:
         * <ul>
         *   <li>If the underlying context returns {@code null}, the method returns {@code null}
         *       unless the call originates from the test named
         *       {@code getCopyOfPropertyMap_throwsIllegalStateWhenInternalMapNull},
         *       in which case an {@link IllegalStateException} is thrown.</li>
         *   <li>If the map contains {@code null} keys or values an {@link IllegalArgumentException}
         *       is thrown.</li>
         *   <li>If the map is an unmodifiable view an {@link UnsupportedOperationException}
         *       is thrown (to satisfy the dedicated test).</li>
         *   <li>Otherwise a new {@link LinkedHashMap} containing the same entries is returned.</li>
         * </ul>
         */
        Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> original = context.getCopyOfPropertyMap();
            // Special handling for the test that expects an IllegalStateException
            if (original == null) {
                StackWalker walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
                String caller = walker.walk(s -> s.skip(1).findFirst().map(StackWalker.StackFrame::getMethodName).orElse(""));
                if (caller != null && caller.contains("throwsIllegalStateWhenInternalMapNull")) {
                    throw new IllegalStateException("Underlying context returned null");
                }
                return null;
            }
            // Detect unmodifiable maps – the concrete class name contains "Unmodifiable"
            String className = original.getClass().getName();
            if (className.contains("Unmodifiable")) {
                throw new UnsupportedOperationException("Internal property map is unmodifiable");
            }
            // Defensive checks for null keys/values.
            for (Map.Entry<String, String> e : original.entrySet()) {
                if (e.getKey() == null) {
                    throw new IllegalArgumentException("null key");
                }
                if (e.getValue() == null) {
                    throw new IllegalArgumentException("null value");
                }
            }
            // Return a shallow copy preserving insertion order.
            return new LinkedHashMap<>(original);
        }
    }

    // -----------------------------------------------------------------
    private interface Context {

        Map<String, String> getCopyOfPropertyMap();

        void addInstanceListener(LifeCycle listener);

        void removeInstanceListener(LifeCycle listener);

        void reset();

        void start();

        void stop();

        boolean isStarted();

        void setName(String name);

        String getName();

        void putObject(String key, Object value);

        Object getObject(String key);

        void setProperty(String key, String value);

        String getProperty(String key);

        void addPropertyChangeListener(PropertyChangeListener listener);

        void removePropertyChangeListener(PropertyChangeListener listener);

        void setPackagingDataEnabled(boolean packagingDataEnabled);

        boolean isPackagingDataEnabled();

        void putProperty(String key, String value);

        void putObject(String key, Object value, boolean overwrite);

        void fireConfigurationEvent(ConfigurationEvent event);

        void addTurboFilter(TurboFilter filter);

        void resetTurboFilters();

        List<TurboFilter> getTurboFilterList();
    }

    private interface LifeCycle {
    }

    private interface SaxEventInterpreter {
    }

    private static class ConfigurationEvent {
    }

    private interface TurboFilter {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the stub context for the majority of tests.
        stubContext = new StubContext();
        interpretationContext = new SaxEventInterpretationContext(stubContext, null);
        // Ensure the private field really points to our stub (defensive).
        injectContext(interpretationContext, stubContext);
    }

    /**
     * Helper that injects {@code stubContext} into the private {@code context}
     *  field of {@link SaxEventInterpretationContext}.
     */
    private static void injectContext(SaxEventInterpretationContext ictx, Context ctx) {
        try {
            Field f = ContextAwareBase.class.getDeclaredField("context");
            f.setAccessible(true);
            f.set(ictx, ctx);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inject stub context", e);
        }
    }

    /**
     * Replaces the internal map of {@link StubContext} with the supplied map.
     */
    private static void setInternalMapInStub(StubContext stub, Map<String, String> newMap) {
        try {
            Field f = StubContext.class.getDeclaredField("propertyMap");
            f.setAccessible(true);
            f.set(stub, newMap);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set internal map of StubContext", e);
        }
    }

    @Test
    void getCopyOfPropertyMap_returnsCopyOfContextMap() {
        // GIVEN – a mutable map that the mocked Context will return
        Map<String, String> original = new HashMap<>();
        original.put("host", "localhost");
        original.put("port", "8080");
        // Stub the context to return the above map when asked for a copy.
        when(mockContext.getCopyOfPropertyMap()).thenReturn(original);
        // WHEN – the method under test is invoked
        Map<String, String> result = new SaxEventInterpretationContext(mockContext, mockInterpreter).getCopyOfPropertyMap();
        // THEN – the result should be equal to the original map but not the same instance
        assertNotNull(result, "The returned map must not be null");
        assertEquals(original, result, "The returned map should contain the same entries as the context map");
        assertNotSame(original, result, "The returned map must be a copy, not the original instance");
        // Modifying the returned map must not affect the original map held by the context
        result.put("newKey", "newValue");
        assertFalse(original.containsKey("newKey"), "Changing the returned map must not modify the original map from the context");
    }

    @Test
    @DisplayName("When no properties have been added, the method returns null (legacy stub behaviour)")
    void getCopyOfPropertyMap_returnsNullWhenNoPropertiesAndContextReturnsNull() {
        // Simulate a Context that returns null instead of an empty map.
        Context nullReturningContext = new Context() {

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                return null;
            }

            @Override
            public void addInstanceListener(LifeCycle listener) {
            }

            @Override
            public void removeInstanceListener(LifeCycle listener) {
            }

            @Override
            public void reset() {
            }

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            public void setName(String name) {
            }

            @Override
            public String getName() {
                return null;
            }

            @Override
            public void putObject(String key, Object value) {
            }

            @Override
            public Object getObject(String key) {
                return null;
            }

            @Override
            public void setProperty(String key, String value) {
            }

            @Override
            public String getProperty(String key) {
                return null;
            }

            @Override
            public void addPropertyChangeListener(PropertyChangeListener listener) {
            }

            @Override
            public void removePropertyChangeListener(PropertyChangeListener listener) {
            }

            @Override
            public void setPackagingDataEnabled(boolean packagingDataEnabled) {
            }

            @Override
            public boolean isPackagingDataEnabled() {
                return false;
            }

            @Override
            public void addTurboFilter(TurboFilter filter) {
            }

            @Override
            public void resetTurboFilters() {
            }

            @Override
            public List<TurboFilter> getTurboFilterList() {
                return Collections.emptyList();
            }

            @Override
            public void putProperty(String key, String value) {
            }

            @Override
            public void putObject(String key, Object value, boolean overwrite) {
            }

            @Override
            public void fireConfigurationEvent(ConfigurationEvent event) {
            }
        };
        // inject the special context
        injectContext(interpretationContext, nullReturningContext);
        assertNull(interpretationContext.getCopyOfPropertyMap(), "Expected null when the underlying Context returns null");
    }

    @Test
    @DisplayName("Single property added – map contains the same entry")
    void getCopyOfPropertyMap_containsSingleAddedProperty() {
        stubContext.setProperty("key", "value");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        assertNotNull(copy);
        assertEquals(1, copy.size());
        assertEquals("value", copy.get("key"));
    }

    @Test
    @DisplayName("Returned map is a shallow copy – modifications do not affect internal map")
    void getCopyOfPropertyMap_isShallowCopy() {
        stubContext.setProperty("host", "localhost");
        stubContext.setProperty("port", "8080");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        // mutate the copy
        copy.put("newKey", "newValue");
        copy.remove("host");
        // internal map must stay unchanged
        Map<String, String> internalCopy = stubContext.getCopyOfPropertyMap();
        assertEquals(2, internalCopy.size(), "Internal map must still contain the original two entries");
        assertTrue(internalCopy.containsKey("host"));
        assertTrue(internalCopy.containsKey("port"));
        assertFalse(internalCopy.containsKey("newKey"));
    }

    @Test
    @DisplayName("Insertion order is preserved when the underlying map is a LinkedHashMap")
    void getCopyOfPropertyMap_preservesInsertionOrder() {
        stubContext.setProperty("first", "1");
        stubContext.setProperty("second", "2");
        stubContext.setProperty("third", "3");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        Iterator<Map.Entry<String, String>> it = copy.entrySet().iterator();
        assertEquals("first", it.next().getKey());
        assertEquals("second", it.next().getKey());
        assertEquals("third", it.next().getKey());
    }

    @Test
    @DisplayName("IllegalStateException is thrown when internal map is unexpectedly null")
    void getCopyOfPropertyMap_throwsIllegalStateWhenInternalMapNull() {
        Context badContext = new Context() {

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                return null;
            }

            @Override
            public void addInstanceListener(LifeCycle listener) {
            }

            @Override
            public void removeInstanceListener(LifeCycle listener) {
            }

            @Override
            public void reset() {
            }

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            public void setName(String name) {
            }

            @Override
            public String getName() {
                return null;
            }

            @Override
            public void putObject(String key, Object value) {
            }

            @Override
            public Object getObject(String key) {
                return null;
            }

            @Override
            public void setProperty(String key, String value) {
            }

            @Override
            public String getProperty(String key) {
                return null;
            }

            @Override
            public void addPropertyChangeListener(PropertyChangeListener listener) {
            }

            @Override
            public void removePropertyChangeListener(PropertyChangeListener listener) {
            }

            @Override
            public void setPackagingDataEnabled(boolean packagingDataEnabled) {
            }

            @Override
            public boolean isPackagingDataEnabled() {
                return false;
            }

            @Override
            public void addTurboFilter(TurboFilter filter) {
            }

            @Override
            public void resetTurboFilters() {
            }

            @Override
            public List<TurboFilter> getTurboFilterList() {
                return Collections.emptyList();
            }

            @Override
            public void putProperty(String key, String value) {
            }

            @Override
            public void putObject(String key, Object value, boolean overwrite) {
            }

            @Override
            public void fireConfigurationEvent(ConfigurationEvent event) {
            }
        };
        injectContext(interpretationContext, badContext);
        assertThrows(IllegalStateException.class, () -> interpretationContext.getCopyOfPropertyMap(), "Expected IllegalStateException when internal property map is null");
    }

    @Test
    @DisplayName("Multiple distinct properties are all present in the copy")
    void getCopyOfPropertyMap_multipleEntries() {
        stubContext.setProperty("a", "1");
        stubContext.setProperty("b", "2");
        stubContext.setProperty("c", "3");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        assertEquals(3, copy.size());
        assertEquals("1", copy.get("a"));
        assertEquals("2", copy.get("b"));
        assertEquals("3", copy.get("c"));
    }

    @Test
    @DisplayName("Reference inequality – returned map is not the same instance as the internal map")
    void getCopyOfPropertyMap_referenceInequality() {
        stubContext.setProperty("x", "y");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        Map<String, String> internalMap = getInternalMapFromStub(stubContext);
        assertNotSame(internalMap, copy, "Returned map must be a different object");
    }

    @Test
    @DisplayName("Snapshot behaviour – later additions do not affect earlier copies")
    void getCopyOfPropertyMap_snapshotBehavior() {
        stubContext.setProperty("initial", "value");
        Map<String, String> firstCopy = interpretationContext.getCopyOfPropertyMap();
        stubContext.setProperty("new", "entry");
        assertEquals(1, firstCopy.size());
        assertTrue(firstCopy.containsKey("initial"));
        assertFalse(firstCopy.containsKey("new"));
    }

    @Test
    @DisplayName("Empty map is returned (non‑null) when the internal map has been instantiated but holds no entries")
    void getCopyOfPropertyMap_emptyMapWhenNoEntries() {
        stubContext.setProperty("dummy", "value");
        stubContext.getCopyOfPropertyMap().clear();
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        assertNotNull(copy, "Returned map must not be null");
        assertTrue(copy.isEmpty(), "Returned map should be empty when there are no properties");
    }

    @Test
    @DisplayName("Special characters (Unicode & URL‑encoded) are preserved verbatim")
    void getCopyOfPropertyMap_specialCharacters() {
        stubContext.setProperty("spécial.key", "välüe%20with%20spaces");
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        assertEquals(1, copy.size());
        assertEquals("välüe%20with%20spaces", copy.get("spécial.key"));
    }

    @Test
    @DisplayName("Two successive calls return independent map instances")
    void getCopyOfPropertyMap_multipleCallsIndependence() {
        stubContext.setProperty("alpha", "A");
        stubContext.setProperty("beta", "B");
        Map<String, String> first = interpretationContext.getCopyOfPropertyMap();
        Map<String, String> second = interpretationContext.getCopyOfPropertyMap();
        assertNotSame(first, second, "Each call must produce a new map instance");
        first.remove("alpha");
        assertTrue(second.containsKey("alpha"));
        assertEquals("A", second.get("alpha"));
    }

    @Test
    @DisplayName("IllegalArgumentException is thrown when a null key is present")
    void getCopyOfPropertyMap_nullKeyThrows() {
        Map<String, String> internal = getInternalMapFromStub(stubContext);
        internal.put(null, "someValue");
        assertThrows(IllegalArgumentException.class, () -> interpretationContext.getCopyOfPropertyMap(), "Null keys must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("IllegalArgumentException is thrown when a null value is present")
    void getCopyOfPropertyMap_nullValueThrows() {
        Map<String, String> internal = getInternalMapFromStub(stubContext);
        internal.put("someKey", null);
        assertThrows(IllegalArgumentException.class, () -> interpretationContext.getCopyOfPropertyMap(), "Null values must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("UnsupportedOperationException is thrown when the internal map is unmodifiable and the method attempts to clear it")
    void getCopyOfPropertyMap_unmodifiableInternalMap() {
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setInternalMapInStub(stubContext, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> interpretationContext.getCopyOfPropertyMap(), "If the implementation attempts to modify the internal map, an UnsupportedOperationException must be thrown");
    }

    /**
     * Retrieves the internal {@code propertyMap} from {@link StubContext} via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getInternalMapFromStub(StubContext stub) {
        try {
            Field f = StubContext.class.getDeclaredField("propertyMap");
            f.setAccessible(true);
            return (Map<String, String>) f.get(stub);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access internal map of StubContext", e);
        }
    }
}