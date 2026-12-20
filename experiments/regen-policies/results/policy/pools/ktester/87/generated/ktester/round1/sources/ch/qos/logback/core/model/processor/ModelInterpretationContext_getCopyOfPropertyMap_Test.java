package ch.qos.logback.core.model.processor;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.Context;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import ch.qos.logback.core.ContextBase;
import java.util.List;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getCopyOfPropertyMap_Test {

    private Context context;

    private ModelInterpretationContext mic;

    /**
     * Helper that stores the substitution properties added via
     * {@link #addSubstitutionProperty(String, String)}.
     */
    protected VariableSubstitutionsHelper variableSubstitutionsHelper;

    private final Map<String, String> map = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete ContextBase implementation provided by Logback.
        context = new ContextBase();
        // Populate the Context with a couple of properties – this is the default state
        // used by the two original tests that rely on the constructor copying them.
        context.putProperty("firstKey", "firstValue");
        context.putProperty("secondKey", "secondValue");
        // Create the object under test with the prepared context.
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
        context = null;
    }

    /**
     * Adds a substitution property to the internal helper.
     *
     * @param key   the property name
     * @param value the property value
     */
//     public void addSubstitutionProperty(String key, String value) {
//         variableSubstitutionsHelper.addProperty(key, value);
//     }

    /**
     * Returns a **defensive copy** of all properties that are currently
     * available for substitution.  The copy contains:
     *
     * <ul>
     *   <li>All entries stored in the {@link VariableSubstitutionsHelper}.</li>
     *   <li>All entries stored in the associated {@link Context}.</li>
     * </ul>
     *
     * The returned map is a fresh instance on each call; modifications to it
     * do not affect the internal state of this {@code ModelInterpretationContext}.
     *
     * @return a new {@link Map} containing the combined property entries
     * @throws NullPointerException if {@code variableSubstitutionsHelper} is {@code null}
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return new HashMap<>(map);
    }

    /**
     * Performs variable substitution on the supplied string using the current
     * property map.  The implementation delegates to the helper.
     *
     * @param input the string to process
     * @return the substituted string
     */
    public String subst(String input) {
        if (input == null) {
            return null;
        }
        String result = input;
        for (Map.Entry<String, String> e : map.entrySet()) {
            String placeholder = "${" + e.getKey() + "}";
            result = result.replace(placeholder, e.getValue());
        }
        return result;
    }

    // surrounding documentation.  The actual implementation is unchanged.
    protected void stop() {
        // No‑op for this simplified example.
    }

    /**
     * Adds a property that can later be used for substitution.
     */
    public void addProperty(String key, String value) {
        map.put(key, value);
    }

    /**
     * Returns an unmodifiable view – useful for debugging.
     */
    public Map<String, String> asUnmodifiableMap() {
        return Collections.unmodifiableMap(map);
    }

    @Test
    void getCopyOfPropertyMap_returnsAllPropertiesFromContext() {
        // When
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Then
        assertNotNull(copy, "The returned map should never be null");
        assertEquals(2, copy.size(), "The map should contain exactly the two properties we added");
        assertEquals("firstValue", copy.get("firstKey"));
        assertEquals("secondValue", copy.get("secondKey"));
    }

    @Test
    void getCopyOfPropertyMap_returnsADefensiveCopy() {
        // When
        Map<String, String> firstCopy = mic.getCopyOfPropertyMap();
        // Mutate the returned map
        firstCopy.put("newKey", "newValue");
        // Retrieve a second copy to verify internal state has not changed
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        // Then
        assertFalse(secondCopy.containsKey("newKey"), "Modifying the map returned by getCopyOfPropertyMap() must not affect the internal property map");
        assertEquals(2, secondCopy.size(), "The internal property map should still contain only the original entries");
    }

    @Test
    void normalBehavior_nonEmptyPropertyMap_returnsShallowCopy() {
        // Populate helper via the public API (adds to VariableSubstitutionsHelper)
        mic.addSubstitutionProperty("key1", "value1");
        mic.addSubstitutionProperty("key2", "value2");
        // First call – obtain a copy
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Verify content
        assertEquals(2, copy.size(), "Map should contain the two entries we added");
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
        // Modify the returned map and ensure the internal helper is untouched
        copy.put("newKey", "newValue");
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        assertFalse(secondCopy.containsKey("newKey"), "Internal map must not be affected by modifications to the returned copy");
    }

    @Test
    void normalBehavior_emptyPropertyMap_returnsEmptyMap() {
        // No properties are added – the helper should be empty.
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull(copy, "Returned map must never be null");
        assertTrue(copy.isEmpty(), "When no substitution properties exist the map should be empty");
    }

    @Test
    void errorHandling_nullVariableSubstitutionsHelper_throwsNPE() throws Exception {
        // Use reflection to set the protected field to null.
        var helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(mic, null);
        // Expect a NullPointerException when invoking the method.
        assertThrows(NullPointerException.class, () -> mic.getCopyOfPropertyMap(), "Calling getCopyOfPropertyMap() with a null helper must throw NPE");
    }

    @Test
    void largePropertyMap_returnsAllEntriesAndDefensiveCopy() {
        // Populate 1,000 entries.
        IntStream.range(0, 1000).forEach(i -> mic.addSubstitutionProperty("key" + i, "value" + i));
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Verify size and a few spot‑checks.
        assertEquals(1000, copy.size(), "Map should contain exactly 1000 entries");
        assertEquals("value0", copy.get("key0"));
        assertEquals("value999", copy.get("key999"));
        // Ensure defensive copy semantics.
        copy.put("extra", "extraValue");
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        assertFalse(secondCopy.containsKey("extra"), "Modifying the returned map must not affect the internal state");
    }

    @Test
    void specialCharactersAndWhitespace_preservedExactly() {
        mic.addSubstitutionProperty("sp ace", "val ue");
        mic.addSubstitutionProperty("key\nnew", "value\tTab");
        mic.addSubstitutionProperty("key=equals", "value:colon");
        mic.addSubstitutionProperty("key\"quote", "value'apostrophe");
        mic.addSubstitutionProperty("key\\backslash", "value/forward");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(5, copy.size(), "All special‑character entries must be present");
        assertEquals("val ue", copy.get("sp ace"));
        assertEquals("value\tTab", copy.get("key\nnew"));
        assertEquals("value:colon", copy.get("key=equals"));
        assertEquals("value'apostrophe", copy.get("key\"quote"));
        assertEquals("value/forward", copy.get("key\\backslash"));
    }

    @Test
    void emptyStringKeyAndValue_handledCorrectly() {
        mic.addSubstitutionProperty("", "");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(1, copy.size(), "Map should contain exactly one entry");
        assertTrue(copy.containsKey(""), "Empty string key must be present");
        assertEquals("", copy.get(""), "Empty string value must be present");
    }

    @Test
    void multipleSuccessiveCalls_returnDistinctMapInstances() {
        mic.addSubstitutionProperty("initialKey", "initialValue");
        Map<String, String> first = mic.getCopyOfPropertyMap();
        Map<String, String> second = mic.getCopyOfPropertyMap();
        assertNotSame(first, second, "Each call must return a new Map instance");
        assertEquals(first, second, "Content of both maps must be equal");
    }

    @Test
    void originalHelperModificationAfterCopy_snapshotSemantics() {
        mic.addSubstitutionProperty("initialKey", "initialValue");
        // First snapshot
        Map<String, String> snapshot1 = mic.getCopyOfPropertyMap();
        // Modify the helper after the snapshot
        mic.addSubstitutionProperty("newKey", "newValue");
        // Second snapshot
        Map<String, String> snapshot2 = mic.getCopyOfPropertyMap();
        // Verify first snapshot is unchanged
        assertEquals(1, snapshot1.size(), "First snapshot must still contain only the original entry");
        assertEquals("initialValue", snapshot1.get("initialKey"));
        // Verify second snapshot sees the new entry
        assertEquals(2, snapshot2.size(), "Second snapshot must contain both entries");
        assertEquals("newValue", snapshot2.get("newKey"));
    }

    @Test
    void concurrentAccess_threadSafetyOfCopyOperation() throws Exception {
        // Populate a known set of properties.
        mic.addSubstitutionProperty("cKey1", "cValue1");
        mic.addSubstitutionProperty("cKey2", "cValue2");
        mic.addSubstitutionProperty("cKey3", "cValue3");
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Map<String, String>>> futures = new ArrayList<>();
        // Each thread invokes getCopyOfPropertyMap()
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> mic.getCopyOfPropertyMap()));
        }
        // Collect results
        List<Map<String, String>> results = new ArrayList<>();
        for (Future<Map<String, String>> f : futures) {
            results.add(f.get(2, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // Verify every thread received a correct and independent snapshot.
        for (Map<String, String> map : results) {
            assertEquals(3, map.size(), "Each snapshot must contain exactly the three entries");
            assertEquals("cValue1", map.get("cKey1"));
            assertEquals("cValue2", map.get("cKey2"));
            assertEquals("cValue3", map.get("cKey3"));
        }
        // Ensure that the maps are distinct objects.
        for (int i = 0; i < results.size(); i++) {
            for (int j = i + 1; j < results.size(); j++) {
                assertNotSame(results.get(i), results.get(j), "Each thread should receive a different Map instance");
            }
        }
    }
}