import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import java.util.TreeMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_createAppenderBags_Test {

    @Mock
    Context mockContext;

//     ModelInterpretationContext mic;

    class LocalThrowingMap implements Map<String, Object> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(String key, Object value) {
            throw new IllegalStateException("Deliberate exception from ThrowingMap");
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return Collections.emptySet();
        }
    }

    /**
     * Simple {@link Map} implementation that throws on {@code put}.
     * Used in a specific test case.
     */
//     class LocalThrowingMap implements Map<String, Object> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(String key, Object value) {
            throw new IllegalStateException("Deliberate exception from ThrowingMap");
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return Collections.emptySet();
        }
    }

    /**
     * Another {@link Map} implementation that throws on {@code put}.
     */
    class ThrowingMap implements Map<String, Object> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(String key, Object value) {
            throw new IllegalStateException("Deliberate exception from ThrowingMap");
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return Collections.emptySet();
        }
    }

//     class LocalThrowingMap implements Map<String, Object> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public Object get(Object key) {
            return null;
        }

        @Override
        public Object put(String key, Object value) {
            throw new IllegalStateException("Deliberate exception from ThrowingMap");
        }

        @Override
        public Object remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends String, ?> m) {
            // no‑op
        }

        @Override
        public void clear() {
            // no‑op
        }

        @Override
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<Object> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
//         mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC in long test suites
        mic = null;
    }

    /**
     * Sets a private field of {@link ModelInterpretationContext} via reflection.
     *
     * @param fieldName
     * 		name of the field
     * @param value
     * 		new value to assign
     */
//     private void setPrivateField(String fieldName, Object value) {
//         try {
//             Field f = ModelInterpretationContext.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             f.set(mic, value);
//         } catch (Exception e) {
//             fail("Failed to set private field '" + fieldName + "': " + e);
//         }
//     }

    /**
     * Retrieves a private field value via reflection.
     *
     * @param fieldName
     * 		name of the field
     * @return the field value
     */
//     private Object getPrivateField(String fieldName) {
//         try {
//             Field f = ModelInterpretationContext.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(mic);
//         } catch (Exception e) {
//             fail("Failed to get private field '" + fieldName + "': " + e);
//             return null;
//         }
//     }

    @Test
    void createAppenderBags_populatesObjectMapWithEmptyBags() {
        // Given – objectMap is initially empty
        assertTrue(mic.getObjectMap().isEmpty(), "Pre‑condition: objectMap should be empty");
        // When
        mic.createAppenderBags();
        // Then – the map contains the two expected keys
        Map<String, Object> map = mic.getObjectMap();
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG), "objectMap must contain key " + JoranConstants.APPENDER_BAG);
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG), "objectMap must contain key " + JoranConstants.APPENDER_REF_BAG);
        // The associated values must be empty HashMaps with the correct generic types
        Object appenderBag = map.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = map.get(JoranConstants.APPENDER_REF_BAG);
        assertNotNull(appenderBag, "Appender bag should not be null");
        assertNotNull(appenderRefBag, "Appender‑ref bag should not be null");
        assertTrue(appenderBag instanceof Map, "Appender bag should be a Map");
        assertTrue(appenderRefBag instanceof Map, "Appender‑ref bag should be a Map");
        // Ensure they are empty
        assertTrue(((Map<?, ?>) appenderBag).isEmpty(), "Appender bag map should be empty after creation");
        assertTrue(((Map<?, ?>) appenderRefBag).isEmpty(), "Appender‑ref bag map should be empty after creation");
    }

    @Test
    void createAppenderBags_overwritesExistingBags() {
        // Given – manually put dummy entries into objectMap
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, "dummy");
        mic.getObjectMap().put(JoranConstants.APPENDER_REF_BAG, "dummy");
        // When
        mic.createAppenderBags();
        // Then – the previous dummy values are replaced by new HashMaps
        Map<String, Object> map = mic.getObjectMap();
        Object appenderBag = map.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = map.get(JoranConstants.APPENDER_REF_BAG);
        assertTrue(appenderBag instanceof Map, "Appender bag should be replaced with a Map");
        assertTrue(appenderRefBag instanceof Map, "Appender‑ref bag should be replaced with a Map");
        assertTrue(((Map<?, ?>) appenderBag).isEmpty(), "Re‑created appender bag should be empty");
        assertTrue(((Map<?, ?>) appenderRefBag).isEmpty(), "Re‑created appender‑ref bag should be empty");
    }

    @Test
    void createAppenderBags_isIdempotent_createsFreshMapsEachCall() {
        // First invocation
        mic.createAppenderBags();
        Map<String, Object> firstMap = mic.getObjectMap();
        Map<?, ?> firstAppenderBag = (Map<?, ?>) firstMap.get(JoranConstants.APPENDER_BAG);
        Map<?, ?> firstAppenderRefBag = (Map<?, ?>) firstMap.get(JoranConstants.APPENDER_REF_BAG);
        // Second invocation
        mic.createAppenderBags();
        Map<String, Object> secondMap = mic.getObjectMap();
        Map<?, ?> secondAppenderBag = (Map<?, ?>) secondMap.get(JoranConstants.APPENDER_BAG);
        Map<?, ?> secondAppenderRefBag = (Map<?, ?>) secondMap.get(JoranConstants.APPENDER_REF_BAG);
        // Verify that the map references are different (fresh instances)
        assertNotSame(firstAppenderBag, secondAppenderBag, "Appender bag map should be a new instance after second call");
        assertNotSame(firstAppenderRefBag, secondAppenderRefBag, "Appender‑ref bag map should be a new instance after second call");
    }

    @Test
    void createAppenderBags_preservesUnrelatedMapEntries() {
        // Add an unrelated entry before invoking the method
        mic.getObjectMap().put("customKey", "customValue");
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        assertEquals("customValue", map.get("customKey"), "Unrelated map entries must remain unchanged");
        // Also ensure the two bag keys are present
        assertTrue(map.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(map.containsKey(JoranConstants.APPENDER_REF_BAG));
    }

    @Test
    void createAppenderBags_nullObjectMap_throwsNullPointerException() throws Exception {
        // Set objectMap to null via reflection
        setPrivateField("objectMap", null);
        assertThrows(NullPointerException.class, () -> mic.createAppenderBags(), "Calling createAppenderBags() with a null objectMap should throw NPE");
    }

    @Test
    void createAppenderBags_overwritesExistingNonMapEntries() {
        // Populate with incompatible types
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, "I am a String");
        mic.getObjectMap().put(JoranConstants.APPENDER_REF_BAG, 12345);
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        Object appenderBag = map.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = map.get(JoranConstants.APPENDER_REF_BAG);
        assertTrue(appenderBag instanceof Map, "Appender bag should be replaced with a Map");
        assertTrue(appenderRefBag instanceof Map, "Appender‑ref bag should be replaced with a Map");
        assertTrue(((Map<?, ?>) appenderBag).isEmpty(), "New appender bag must be empty");
        assertTrue(((Map<?, ?>) appenderRefBag).isEmpty(), "New appender‑ref bag must be empty");
    }

//     @Test
//     void createAppenderBags_returnsMutableEmptyMaps() {
//         mic.createAppenderBags();
//         @SuppressWarnings("unchecked")
//         Map<String, Object> appenderBag = (Map<String, Object>) mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
//         // Insert a dummy entry
//         @SuppressWarnings("unchecked")
//         Appender<Object> dummyAppender = mock(Appender.class);
//         appenderBag.put("myAppender", dummyAppender);
//         assertEquals(1, appenderBag.size(), "Map should contain the inserted entry");
//         assertSame(dummyAppender, appenderBag.get("myAppender"), "Inserted appender must be retrievable");
//     }

    @Test
    void createAppenderBags_worksWithCustomMapImplementation_TreeMap() {
        // Replace objectMap with a TreeMap via reflection
        TreeMap<String, Object> customMap = new TreeMap<>();
        setPrivateField("objectMap", customMap);
        mic.createAppenderBags();
        assertTrue(customMap.containsKey(JoranConstants.APPENDER_BAG), "TreeMap should contain APPENDER_BAG after creation");
        assertTrue(customMap.containsKey(JoranConstants.APPENDER_REF_BAG), "TreeMap should contain APPENDER_REF_BAG after creation");
        assertTrue(customMap.get(JoranConstants.APPENDER_BAG) instanceof Map, "Value for APPENDER_BAG must be a Map");
        assertTrue(customMap.get(JoranConstants.APPENDER_REF_BAG) instanceof Map, "Value for APPENDER_REF_BAG must be a Map");
    }

    @Test
    void createAppenderBags_doesNotAlterUnrelatedInternalState() throws Exception {
        // Capture snapshots of the fields before the call
        Stack<Object> objectStackBefore = mic.getObjectStack();
        @SuppressWarnings("unchecked")
        Stack<Model> modelStackBefore = (Stack<Model>) getPrivateField("modelStack");
        @SuppressWarnings("unchecked")
        Map<String, String> propertiesMapBefore = (Map<String, String>) getPrivateField("propertiesMap");
        @SuppressWarnings("unchecked")
        Map<String, String> importMapBefore = (Map<String, String>) getPrivateField("importMap");
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> depDefListBefore = (List<DependencyDefinition>) getPrivateField("dependencyDefinitionList");
        @SuppressWarnings("unchecked")
        List<String> startedDependeesBefore = (List<String>) getPrivateField("startedDependees");
        Object configuratorHintBefore = getPrivateField("configuratorHint");
        Model topModelBefore = mic.getTopModel();
        mic.createAppenderBags();
        // Verify references are unchanged
        assertSame(objectStackBefore, mic.getObjectStack(), "objectStack reference must stay unchanged");
        Stack<Model> modelStackAfter = (Stack<Model>) getPrivateField("modelStack");
        assertSame(modelStackBefore, modelStackAfter, "modelStack reference must stay unchanged");
        assertSame(propertiesMapBefore, getPrivateField("propertiesMap"), "propertiesMap reference must stay unchanged");
        assertSame(importMapBefore, getPrivateField("importMap"), "importMap reference must stay unchanged");
        assertSame(depDefListBefore, getPrivateField("dependencyDefinitionList"), "dependencyDefinitionList reference must stay unchanged");
        assertSame(startedDependeesBefore, getPrivateField("startedDependees"), "startedDependees reference must stay unchanged");
        assertSame(configuratorHintBefore, getPrivateField("configuratorHint"), "configuratorHint reference must stay unchanged");
        assertSame(topModelBefore, mic.getTopModel(), "topModel reference must stay unchanged");
    }

    @Test
    void createAppenderBags_unmodifiableMap_throwsUnsupportedOperationException() {
        // Wrap a mutable map with Collections.unmodifiableMap
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setPrivateField("objectMap", unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> mic.createAppenderBags(), "Putting into an unmodifiable map should throw UnsupportedOperationException");
    }

    @Test
    void createAppenderBags_incompatibleKeyTypeMap_throwsClassCastException() {
        // TreeMap<Integer, Object> with an existing Integer key to force comparator usage
        TreeMap<Integer, Object> intKeyMap = new TreeMap<>();
        intKeyMap.put(1, "dummy");
        setPrivateField("objectMap", intKeyMap);
        // The put with a String key will cause a ClassCastException inside TreeMap
        assertThrows(ClassCastException.class, () -> mic.createAppenderBags(), "Inserting a String key into a TreeMap<Integer,?> should throw ClassCastException");
    }

    @Test
    void createAppenderBags_customMapThrowsRuntimeException() {
        // Custom map that throws IllegalStateException on put
        class LocalThrowingMap implements Map<String, Object> {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object put(String key, Object value) {
                throw new IllegalStateException("Deliberate exception from ThrowingMap");
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ?> m) {
                // no‑op
            }

            @Override
            public void clear() {
                // no‑op
            }

            @Override
            public Set<String> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<Object> values() {
                return Collections.emptyList();
            }

            @Override
            public Set<Entry<String, Object>> entrySet() {
                return Collections.emptySet();
            }
        }
        setPrivateField("objectMap", new LocalThrowingMap());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mic.createAppenderBags(), "The custom map should propagate its RuntimeException");
        assertEquals("Deliberate exception from ThrowingMap", ex.getMessage());
    }
}