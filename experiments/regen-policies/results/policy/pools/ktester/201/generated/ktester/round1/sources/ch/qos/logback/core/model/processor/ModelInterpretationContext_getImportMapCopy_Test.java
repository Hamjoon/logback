package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImportMapCopy_Test {

    private ModelInterpretationContext mic;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation (ContextBase) – it has no external side‑effects.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        mic = null;
        context = null;
    }

    @Test
    void getImportMapCopy_returnsEmptyMapWhenNoImportsAdded() {
        // GIVEN: a freshly created ModelInterpretationContext (no imports added)
        // WHEN
        Map<String, String> copy = mic.getImportMapCopy();
        // THEN
        assertNotNull(copy, "The returned map should never be null");
        assertTrue(copy.isEmpty(), "The copy should be empty when no imports have been added");
    }

    @Test
    void getImportMapCopy_returnsASeparateCopyOfTheImportMap() {
        // GIVEN
        mic.addImport("stemA", "com.example.ClassA");
        mic.addImport("stemB", "com.example.ClassB");
        // WHEN
        Map<String, String> copy = mic.getImportMapCopy();
        // THEN
        // The copy contains the same entries as the internal importMap
        Map<String, String> expected = new HashMap<>();
        expected.put("stemA", "com.example.ClassA");
        expected.put("stemB", "com.example.ClassB");
        assertEquals(expected, copy, "The copy should contain all imports added to the context");
        // AND: modifying the returned map must not affect the internal state
        copy.put("stemC", "com.example.ClassC");
        assertFalse(mic.getImportMapCopy().containsKey("stemC"), "Changing the returned map must not modify the original importMap inside ModelInterpretationContext");
    }

    @Test
    @DisplayName("getImportMapCopy - populated import map")
    void getImportMapCopy_populatedImportMap() {
        // GIVEN: two imports have been added
        mic.addImport("myStem", "java.lang.String");
        mic.addImport("otherStem", "java.util.List");
        // WHEN
        Map<String, String> copy = mic.getImportMapCopy();
        // THEN
        Map<String, String> expected = new HashMap<>();
        expected.put("myStem", "java.lang.String");
        expected.put("otherStem", "java.util.List");
        assertEquals(expected, copy, "After adding imports, getImportMapCopy() should return a map containing all mappings");
    }

    @Test
    @DisplayName("getImportMapCopy - copy independence after internal mutation")
    void getImportMapCopy_copyIndependenceAfterInternalMutation() {
        // GIVEN: an initial import
        mic.addImport("initialStem", "java.lang.Integer");
        Map<String, String> firstCopy = mic.getImportMapCopy();
        // WHEN: a new import is added after the copy has been taken
        mic.addImport("newStem", "java.lang.Double");
        Map<String, String> secondCopy = mic.getImportMapCopy();
        // THEN: the first copy must remain unchanged
        Map<String, String> expectedFirst = new HashMap<>();
        expectedFirst.put("initialStem", "java.lang.Integer");
        assertEquals(expectedFirst, firstCopy, "The previously obtained copy must not reflect later modifications to the internal importMap");
        // AND: the second copy reflects both entries
        Map<String, String> expectedSecond = new HashMap<>();
        expectedSecond.put("initialStem", "java.lang.Integer");
        expectedSecond.put("newStem", "java.lang.Double");
        assertEquals(expectedSecond, secondCopy, "A fresh copy after mutation should contain the new entry as well");
    }

    @Test
    @DisplayName("getImportMapCopy - returned map is a new instance")
    void getImportMapCopy_returnsNewInstance() {
        // GIVEN: the context already contains an import (to avoid the trivial empty‑map case)
        mic.addImport("someStem", "some.Fqcn");
        // WHEN
        Map<String, String> firstCopy = mic.getImportMapCopy();
        Map<String, String> secondCopy = mic.getImportMapCopy();
        // THEN: each call must produce a distinct object
        assertNotSame(firstCopy, secondCopy, "Each invocation of getImportMapCopy() should return a new HashMap instance");
        // AND: the returned map must not be the same instance as the internal map.
        // We cannot access the internal map directly, but we can prove that mutating the
        // returned map does not affect subsequent copies.
        firstCopy.put("extraStem", "extra.Fqcn");
        assertFalse(mic.getImportMapCopy().containsKey("extraStem"), "Mutating the returned map must not affect the internal importMap");
    }

    @Test
    @DisplayName("getImportMapCopy - handling of null keys and values (if allowed)")
    void getImportMapCopy_handlesNullKeyAndValue() {
        // GIVEN: addImport is called with null arguments (the API permits nulls)
        mic.addImport(null, null);
        // WHEN
        Map<String, String> copy = mic.getImportMapCopy();
        // THEN
        assertEquals(1, copy.size(), "Map should contain exactly one entry");
        assertTrue(copy.containsKey(null), "Map should contain a null key");
        assertTrue(copy.containsValue(null), "Map should contain a null value");
        assertNull(copy.get(null), "Value associated with null key should be null");
    }
}
