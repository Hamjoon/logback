package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addImport_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple mock Context – the concrete behavior of Context is not required
        mockContext = org.mockito.Mockito.mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        mic = null;
        mockContext = null;
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("", "com.example.EmptyStem", "empty stem"), Arguments.of(" myClass ", "com.example.WhitespaceStem", "stem with surrounding whitespace"), Arguments.of("my$Class#1", "com.example.SpecialChars", "stem with special characters"), Arguments.of("класс", "com.example.Класс", "stem with Unicode characters"));
    }

    /**
     * Helper that sets the {@code importMap} field of {@link ModelInterpretationContext}
     * using reflection.
     */
    private void setImportMap(Object mapInstance) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("importMap");
        f.setAccessible(true);
        f.set(mic, mapInstance);
    }

    @Test
    void addImport_shouldStoreMappingInImportMap() {
        // given
        String stem = "myStem";
        String fqcn = "com.example.MyClass";
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(fqcn, mic.getImport(stem), "The import map should return the fully‑qualified class name for the given stem");
        // also verify the copy method reflects the entry
        assertTrue(mic.getImportMapCopy().containsKey(stem), "The copy of the import map should contain the stem key");
        assertEquals(fqcn, mic.getImportMapCopy().get(stem), "The copy of the import map should contain the correct mapping");
    }

    @Test
    void addImport_shouldOverrideExistingMappingWhenStemAlreadyPresent() {
        // given
        String stem = "duplicateStem";
        String firstClass = "com.example.FirstClass";
        String secondClass = "com.example.SecondClass";
        mic.addImport(stem, firstClass);
        assertEquals(firstClass, mic.getImport(stem), "Pre‑condition: first import should be stored");
        // when
        mic.addImport(stem, secondClass);
        // then
        assertEquals(secondClass, mic.getImport(stem), "Adding an import with an existing stem should replace the previous mapping");
        assertEquals(secondClass, mic.getImportMapCopy().get(stem), "The copy of the import map should reflect the overridden value");
    }

    @Test
    void addImport_shouldAllowNullStemAndClassName() {
        // given
        String nullStem = null;
        String nullClass = null;
        // when
        mic.addImport(nullStem, nullClass);
        // then
        // HashMap permits null keys and values; the method should not throw.
        assertNull(mic.getImport(nullStem), "Retrieving with a null stem should return null because the stored value is null");
        assertTrue(mic.getImportMapCopy().containsKey(nullStem), "The copy of the import map should contain the null key");
        assertNull(mic.getImportMapCopy().get(nullStem), "The value associated with the null key should be null");
    }

    @ParameterizedTest(name = "addImport with {2}")
    @MethodSource("edgeCaseProvider")
    void addImport_edgeCases(String stem, String fqcn, String description) {
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(fqcn, mic.getImport(stem), () -> "Import map should store and retrieve the value for " + description);
        assertTrue(mic.getImportMapCopy().containsKey(stem), () -> "Copy should contain the key for " + description);
    }

    @Test
    void addImport_mapIntegrity_initialAndSubsequentAdds() {
        // first entry
        mic.addImport("A", "com.example.A");
        Map<String, String> copyAfterA = mic.getImportMapCopy();
        assertEquals(1, copyAfterA.size(), "After first addImport the map size should be 1");
        assertEquals("com.example.A", copyAfterA.get("A"));
        // second distinct entry
        mic.addImport("B", "com.example.B");
        Map<String, String> copyAfterB = mic.getImportMapCopy();
        assertEquals(2, copyAfterB.size(), "After adding a second distinct entry the map size should be 2");
        assertEquals("com.example.B", copyAfterB.get("B"));
        assertEquals("com.example.A", copyAfterB.get("A"));
        // third distinct entry
        mic.addImport("C", "com.example.C");
        Map<String, String> copyAfterC = mic.getImportMapCopy();
        assertEquals(3, copyAfterC.size(), "After adding a third distinct entry the map size should be 3");
        assertEquals("com.example.C", copyAfterC.get("C"));
        // overwrite existing key "B"
        mic.addImport("B", "com.example.BUpdated");
        Map<String, String> copyAfterOverwrite = mic.getImportMapCopy();
        assertEquals(3, copyAfterOverwrite.size(), "Overwriting an existing key must not change the map size");
        assertEquals("com.example.BUpdated", copyAfterOverwrite.get("B"));
    }

    @Test
    void addImport_unknownKeyRetrieval_returnsNull() {
        // known entry
        mic.addImport("known", "com.example.SomeClass");
        // unknown key
        assertNull(mic.getImport("nonExistentKey"), "Retrieving a stem that has never been added should return null");
    }

    @Test
    void getImportMapCopy_isIndependentFromInternalMap() {
        // populate several entries
        mic.addImport("X", "com.example.X");
        mic.addImport("Y", "com.example.Y");
        mic.addImport("Z", "com.example.Z");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(3, copy.size(), "Copy should contain all current entries");
        // mutate the copy
        copy.remove("X");
        copy.put("Y", "modified");
        // internal map must stay unchanged
        assertEquals(3, mic.getImportMapCopy().size(), "Internal importMap size must remain unchanged after mutating the copy");
        assertEquals("com.example.Y", mic.getImport("Y"), "Value for Y in the internal map must stay unchanged");
        assertEquals("com.example.X", mic.getImport("X"), "Removed key X must still be present in the internal map");
    }

    @Test
    void addImport_whenInternalImportMapIsNull_throwsNPE() throws Exception {
        // Simulate a mis‑configured instance where importMap is null
        setImportMap(null);
        // The method should throw a NullPointerException when trying to put into a null map
        assertThrows(NullPointerException.class, () -> mic.addImport("anyStem", "com.example.AnyClass"), "addImport should propagate NPE when internal importMap is null");
    }

    @Test
    void addImport_whenInternalImportMapIsUnmodifiable_throwsUnsupportedOperationException() throws Exception {
        // Wrap a normal HashMap with Collections.unmodifiableMap
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setImportMap(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> mic.addImport("key", "com.example.Value"), "addImport should raise UnsupportedOperationException when importMap is unmodifiable");
    }

    @Test
    void addImport_whenInternalImportMapIsConcurrentHashMap_nullKey_throwsNPE() throws Exception {
        // ConcurrentHashMap does not allow null keys
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        setImportMap(concurrent);
        assertThrows(NullPointerException.class, () -> mic.addImport(null, "com.example.SomeClass"), "ConcurrentHashMap should reject null keys with NPE");
    }

    @Test
    void addImport_whenInternalImportMapIsConcurrentHashMap_nullValue_throwsNPE() throws Exception {
        // ConcurrentHashMap does not allow null values
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        setImportMap(concurrent);
        assertThrows(NullPointerException.class, () -> mic.addImport("validStem", null), "ConcurrentHashMap should reject null values with NPE");
    }
}