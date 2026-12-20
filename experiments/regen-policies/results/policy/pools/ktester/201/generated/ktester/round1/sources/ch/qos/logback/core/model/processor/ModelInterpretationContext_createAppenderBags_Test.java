package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import ch.qos.logback.core.Appender;

class ModelInterpretationContext_createAppenderBags_Test {

    private ModelInterpretationContext mic;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation (ContextBase) – it has no heavy side‑effects.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        mic = null;
        context = null;
    }

    @Test
    void createAppenderBags_populatesObjectMapWithExpectedKeys() {
        // Verify initial state: objectMap should be empty (or at least not contain the target keys).
        Map<String, Object> beforeMap = mic.getObjectMap();
        assertFalse(beforeMap.containsKey(JoranConstants.APPENDER_BAG), "Object map should not contain APPENDER_BAG before invocation");
        assertFalse(beforeMap.containsKey(JoranConstants.APPENDER_REF_BAG), "Object map should not contain APPENDER_REF_BAG before invocation");
        // Invoke the method under test.
        mic.createAppenderBags();
        // Retrieve the map after invocation.
        Map<String, Object> afterMap = mic.getObjectMap();
        // The map must contain exactly the two expected entries.
        assertTrue(afterMap.containsKey(JoranConstants.APPENDER_BAG), "Object map must contain APPENDER_BAG after createAppenderBags");
        assertTrue(afterMap.containsKey(JoranConstants.APPENDER_REF_BAG), "Object map must contain APPENDER_REF_BAG after createAppenderBags");
        // Verify the types of the stored values.
        Object appenderBag = afterMap.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = afterMap.get(JoranConstants.APPENDER_REF_BAG);
        assertTrue(appenderBag instanceof Map, "APPENDER_BAG should be a Map instance");
        assertTrue(appenderRefBag instanceof Map, "APPENDER_REF_BAG should be a Map instance");
        // The generic type information is erased at runtime, but we can still check that the maps are empty.
        @SuppressWarnings("unchecked")
        Map<String, ?> appenderBagMap = (Map<String, ?>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, ?> appenderRefBagMap = (Map<String, ?>) appenderRefBag;
        assertTrue(appenderBagMap.isEmpty(), "APPENDER_BAG map should be initially empty");
        assertTrue(appenderRefBagMap.isEmpty(), "APPENDER_REF_BAG map should be initially empty");
    }

    @Test
    void createAppenderBags_overwritesExistingEntries() {
        // Pre‑populate the object map with dummy entries for the same keys.
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, "dummy");
        mic.getObjectMap().put(JoranConstants.APPENDER_REF_BAG, "dummyRef");
        // Call the method – it should replace the previous values with new HashMaps.
        mic.createAppenderBags();
        Map<String, Object> afterMap = mic.getObjectMap();
        assertTrue(afterMap.get(JoranConstants.APPENDER_BAG) instanceof Map, "Existing APPENDER_BAG entry should be replaced with a Map");
        assertTrue(afterMap.get(JoranConstants.APPENDER_REF_BAG) instanceof Map, "Existing APPENDER_REF_BAG entry should be replaced with a Map");
    }

    @Test
    void createAppenderBags_preservesUnrelatedEntries() {
        // Add an unrelated entry before invoking the method.
        mic.getObjectMap().put("existingKey", "existingValue");
        mic.createAppenderBags();
        Map<String, Object> afterMap = mic.getObjectMap();
        // Unrelated entry must still be present.
        assertEquals("existingValue", afterMap.get("existingKey"), "Existing unrelated entry must be retained");
        // The two appender bags must also be present.
        assertTrue(afterMap.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(afterMap.containsKey(JoranConstants.APPENDER_REF_BAG));
        // Total size should be 3.
        assertEquals(3, afterMap.size(), "Object map size should be 3 after adding the two bags");
    }

    @Test
    void createAppenderBags_nullObjectMap_throwsNullPointerException() {
        // Directly set the package‑private field to null (test class is in the same package).
        mic.objectMap = null;
        assertThrows(NullPointerException.class, () -> mic.createAppenderBags(), "Calling createAppenderBags() with a null objectMap must throw NPE");
    }

    @Test
    void createAppenderBags_unmodifiableMap_throwsUnsupportedOperationException() {
        // Replace the backing map with an unmodifiable wrapper.
        mic.objectMap = Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> mic.createAppenderBags(), "Attempting to put into an unmodifiable map must throw UOE");
    }

    @Test
    void createAppenderBags_nullValuesAreReplacedWithHashMaps() {
        // Insert the two keys with explicit null values.
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, null);
        mic.getObjectMap().put(JoranConstants.APPENDER_REF_BAG, null);
        mic.createAppenderBags();
        Map<String, Object> afterMap = mic.getObjectMap();
        assertNotNull(afterMap.get(JoranConstants.APPENDER_BAG), "APPENDER_BAG entry must be non‑null after creation");
        assertNotNull(afterMap.get(JoranConstants.APPENDER_REF_BAG), "APPENDER_REF_BAG entry must be non‑null after creation");
        assertTrue(afterMap.get(JoranConstants.APPENDER_BAG) instanceof HashMap, "APPENDER_BAG should be a fresh HashMap");
        assertTrue(afterMap.get(JoranConstants.APPENDER_REF_BAG) instanceof HashMap, "APPENDER_REF_BAG should be a fresh HashMap");
    }

    @Test
    void createAppenderBags_insertedMapsAreMutable() {
        mic.createAppenderBags();
        Map<String, Object> map = mic.getObjectMap();
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) map.get(JoranConstants.APPENDER_BAG);
        // The map should be mutable – inserting a dummy entry must succeed.
        assertDoesNotThrow(() -> appenderBag.put("dummy", null), "The map inserted by createAppenderBags() must be mutable");
        assertTrue(appenderBag.containsKey("dummy"), "Inserted dummy entry should be present");
    }

    @Test
    void createAppenderBags_customMapThrowsIllegalArgumentExceptionOnFirstPut() {
        // Custom map that throws IllegalArgumentException when the key equals APPENDER_BAG.
        Map<String, Object> throwingMap = new AbstractMap<>() {

            private final Map<String, Object> delegate = new HashMap<>();

            @Override
            public Object put(String key, Object value) {
                if (JoranConstants.APPENDER_BAG.equals(key)) {
                    throw new IllegalArgumentException("Disallowed key: " + key);
                }
                return delegate.put(key, value);
            }

            @Override
            public Set<Entry<String, Object>> entrySet() {
                return delegate.entrySet();
            }
        };
        mic.objectMap = throwingMap;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.createAppenderBags(), "The custom map should propagate IllegalArgumentException from the first put");
        assertTrue(ex.getMessage().contains(JoranConstants.APPENDER_BAG), "Exception message should mention the disallowed key");
    }
}