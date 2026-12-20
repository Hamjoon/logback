import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addImport_Test {

//     private ModelInterpretationContext mic;

    /**
     * Simple data holder used by a few tests.
     */
    class Step {

        final String stem;

        final String fqcn;

        final String expectedValue;

        final int expectedSize;

        final String description;

        Step(String stem, String fqcn, String expectedValue, int expectedSize, String description) {
            this.stem = stem;
            this.fqcn = fqcn;
            this.expectedValue = expectedValue;
            this.expectedSize = expectedSize;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
//         mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> functionalityCases() {
        // New entry in an empty map
        // Overwrite existing stem
        // Null stem
        // Null fqcn
        // Both arguments null
        return Stream.of(Arguments.of("myStem", "com.example.MyClass", "com.example.MyClass", 1, "Adds a new import entry when the map is initially empty."), Arguments.of("myStem", "com.example.NewClass", "com.example.NewClass", 1, "Adds an import with an existing stem, replacing the old value."), Arguments.of(null, "com.example.NullStemClass", "com.example.NullStemClass", 1, "HashMap permits a null key; the mapping should be stored."), Arguments.of("nullValueStem", null, null, 1, "HashMap permits null values; the entry should be stored."), Arguments.of(null, null, null, 1, "Both stem and fqcn are null – map should contain a single null key/value."));
    }

    private static String generateString(char ch, int length) {
        char[] arr = new char[length];
        Arrays.fill(arr, ch);
        return new String(arr);
    }

    @Test
    void addImport_shouldStoreMapping() {
        // given
        String stem = "myStem";
        String fqcn = "com.example.MyClass";
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(fqcn, mic.getImport(stem), "The import map should return the fully‑qualified class name for the given stem.");
        Map<String, String> copy = mic.getImportMapCopy();
        assertTrue(copy.containsKey(stem), "The copy of the import map should contain the stem key.");
        assertEquals(fqcn, copy.get(stem), "The copy of the import map should contain the correct value.");
    }

    @Test
    void addImport_shouldOverrideExistingMapping() {
        // given
        String stem = "duplicateStem";
        String firstClass = "com.example.FirstClass";
        String secondClass = "com.example.SecondClass";
        mic.addImport(stem, firstClass);
        assertEquals(firstClass, mic.getImport(stem));
        // when
        mic.addImport(stem, secondClass);
        // then
        assertEquals(secondClass, mic.getImport(stem), "Adding an import with an existing stem should replace the previous mapping.");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(1, copy.size(), "Only one entry should exist for the stem after replacement.");
        assertEquals(secondClass, copy.get(stem));
    }

    @Test
    void addImport_allowsNullStem() {
        // given
        String stem = null;
        String fqcn = "com.example.NullStemClass";
        // when
        mic.addImport(stem, fqcn);
        // then
        // HashMap permits a single null key, so we verify that behaviour.
        assertEquals(fqcn, mic.getImport(stem));
        Map<String, String> copy = mic.getImportMapCopy();
        assertTrue(copy.containsKey(null));
        assertEquals(fqcn, copy.get(null));
    }

    @Test
    void addImport_allowsNullFqcn() {
        // given
        String stem = "nullClass";
        String fqcn = null;
        // when
        mic.addImport(stem, fqcn);
        // then
        assertNull(mic.getImport(stem), "The stored value for the stem should be null.");
        Map<String, String> copy = mic.getImportMapCopy();
        assertTrue(copy.containsKey(stem));
        assertNull(copy.get(stem));
    }

    @ParameterizedTest(name = "{index} ⇒ stem={0}, fqcn={1}, expectedSize={3}")
    @MethodSource("functionalityCases")
    void addImport_functionality(String stem, String fqcn, String expectedValue, int expectedSize, String description) {
        // given – the description is only for readability in the test report
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(expectedValue, mic.getImport(stem), "Import map should return the expected value for the given stem.");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(expectedSize, copy.size(), "Import map size should match the expected size after insertion.");
        assertTrue(copy.containsKey(stem), "Copy of the import map must contain the stem key.");
        assertEquals(expectedValue, copy.get(stem), "Copy of the import map must contain the correct value.");
    }

    @Test
    void addImport_edgeCaseSequence() {
        // Helper to assert map size and value after each step
        List<Step> steps = List.of(new Step("firstStem", "com.example.FirstClass", "com.example.FirstClass", 1, "Add first entry to an empty import map."), new Step("secondStem", "com.example.SecondClass", "com.example.SecondClass", 2, "Add a second distinct entry; first entry must stay unchanged."), new Step("firstStem", "com.example.FirstClass", "com.example.FirstClass", 2, "Re‑adding the same key/value pair should not change map size."), new Step("", "com.example.EmptyStemClass", "com.example.EmptyStemClass", 3, "Empty‑string stem should be accepted as a key."), new Step("emptyFqcnStem", "", "", 4, "Empty‑string fqcn should be stored as the value."), new Step("   ", "com.example.WhitespaceStem", "com.example.WhitespaceStem", 5, "Stem consisting only of whitespace is a valid key."), new Step("!@#$%^&*()_+", "com.example.SpecialCharsClass", "com.example.SpecialCharsClass", 6, "Stem with special characters should be stored correctly."), new Step(generateString('L', 1000), generateString('V', 1000), generateString('V', 1000), 7, "Long strings should be handled without truncation."), new Step(null, "com.example.AfterNullKey", "com.example.AfterNullKey", 7, "A second insertion with a null key overwrites the previous null‑key entry."));
        for (Step s : steps) {
            mic.addImport(s.stem, s.fqcn);
            assertEquals(s.expectedValue, mic.getImport(s.stem), "Failed at step: " + s.description);
            Map<String, String> copy = mic.getImportMapCopy();
            assertEquals(s.expectedSize, copy.size(), "Map size mismatch after step: " + s.description);
            assertTrue(copy.containsKey(s.stem), "Copy should contain key after step: " + s.description);
            assertEquals(s.expectedValue, copy.get(s.stem), "Copy value mismatch after step: " + s.description);
        }
    }

//     @Test
//     void addImport_whenImportMapIsNull_throwsNullPointerException() throws Exception {
//         // Force importMap to be null using reflection (works even if field becomes private later)
//         Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
//         importMapField.setAccessible(true);
//         importMapField.set(mic, null);
//         // The method should now throw NPE when trying to put into a null map
//         assertThrows(NullPointerException.class, () -> mic.addImport("anyStem", "com.example.AnyClass"), "Adding an import while internal importMap is null should throw NullPointerException.");
//     }

//     @Test
//     void addImport_whenImportMapIsUnmodifiable_throwsUnsupportedOperationException() throws Exception {
//         // Replace the mutable map with an unmodifiable view
//         Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
//         importMapField.setAccessible(true);
//         importMapField.set(mic, Collections.unmodifiableMap(new HashMap<>()));
//         // The put operation must fail with UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> mic.addImport("unmodifiableStem", "com.example.UnmodifiableClass"), "Adding an import to an unmodifiable map should throw UnsupportedOperationException.");
//     }
}