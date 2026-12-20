package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImport_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // the class under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        mic = new ModelInterpretationContext(mockContext);
        // scenarios. The map is populated once per test execution.
        mic.addImport("mappedStem", "com.example.MappedClass");
        // explicit null value
        mic.addImport("nullValueStem", null);
        // empty string value
        mic.addImport("emptyValueStem", "");
        // spaces are part of the key
        mic.addImport("  spacedStem  ", "com.example.SpacedClass");
        mic.addImport("secondStem", "com.example.SecondClass");
        // Additional distinct entry to verify that unrelated mappings do not interfere
        mic.addImport("anotherStem", "com.example.AnotherClass");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference (helps GC in large test suites)
        mic = null;
    }

    /**
     * Supplies a stream of arguments matching the JSON test cases.
     * The provider also prepares the {@code importMap} via {@code addImport}
     * for the cases that need a pre‑existing mapping.
     */
    private static Stream<Arguments> provideImportScenarios() {
        // Helper to add an import to a fresh ModelInterpretationContext instance.
        // Since the test method receives a fresh 'mic' (created in @BeforeEach),
        // we must configure the map inside the test method itself.
        // To keep the provider pure, we only return the raw inputs; the test
        // method will add the necessary mappings based on the stem value.
        return Stream.of(// unmapped stem (already covered by a dedicated test, but kept here for completeness)
        Arguments.of("unmappedStem", "unmappedStem"), // mapped stem
        Arguments.of("mappedStem", "com.example.MappedClass"), // empty string stem with no mapping
        Arguments.of("", ""), // key present with null value – should behave like “no mapping”
        Arguments.of("nullValueStem", "nullValueStem"), // key present with empty string value – mapping overrides stem
        Arguments.of("emptyValueStem", ""), // stem with leading/trailing spaces that matches a map entry exactly
        Arguments.of("  spacedStem  ", "com.example.SpacedClass"), // case‑sensitive miss
        Arguments.of("CaseSensitiveStem", "CaseSensitiveStem"), // multiple imports – ensure correct one is returned
        Arguments.of("secondStem", "com.example.SecondClass"));
    }

    @Test
    void getImport_returnsNull_whenStemIsNull() {
        // GIVEN a null stem
        // WHEN
        String result = mic.getImport(null);
        // THEN
        assertNull(result, "getImport(null) should return null");
    }

    @Test
    void getImport_returnsStem_whenNoMappingExists() {
        // GIVEN a stem that has not been added to the import map
        String stem = "com.example.UnmappedClass";
        // WHEN
        String result = mic.getImport(stem);
        // THEN
        assertEquals(stem, result, "When the stem is not present in the import map, getImport should return the original stem");
    }

    @Test
    void getImport_returnsMappedValue_whenMappingExists() {
        // GIVEN a stem that has been added via addImport()
        String stem = "MyClass";
        String fullyQualified = "com.example.project.MyClassImpl";
        mic.addImport(stem, fullyQualified);
        // WHEN
        String result = mic.getImport(stem);
        // THEN
        assertEquals(fullyQualified, result, "When the stem is present in the import map, getImport should return the mapped fully‑qualified class name");
    }

    @Test
    void getImport_isCaseSensitive() {
        // GIVEN a mapping for a specific case
        mic.addImport("my.Class", "com.example.MyClass");
        // WHEN
        String resultSameCase = mic.getImport("my.Class");
        String resultDifferentCase = mic.getImport("My.Class");
        // THEN
        assertEquals("com.example.MyClass", resultSameCase, "Exact case match should return the mapped value");
        assertEquals("My.Class", resultDifferentCase, "Different case should be treated as unmapped and return the original stem");
    }

    @ParameterizedTest(name = "[{index}] stem=''{0}'' → expected=''{1}''")
    @MethodSource("provideImportScenarios")
    void getImport_variousScenarios(String stem, String expected) {
        // GIVEN the appropriate import map configuration is already set up
        // (the provider method takes care of populating the map where needed)
        // WHEN
        String actual = mic.getImport(stem);
        // THEN
        assertEquals(expected, actual, () -> String.format("getImport('%s') should return '%s'", stem, expected));
    }

    @Test
    void getImport_throws_NullPointerException_whenImportMapIsNull() throws Exception {
        // GIVEN an instance whose internal importMap field has been set to null via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mic.getImport("anyStem"), "When importMap is null, getImport should throw NullPointerException");
    }
}
