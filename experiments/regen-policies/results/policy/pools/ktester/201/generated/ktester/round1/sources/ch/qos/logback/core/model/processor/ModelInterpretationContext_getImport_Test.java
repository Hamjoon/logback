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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImport_Test {

    @Mock
    Context // a dummy Context – its behaviour is not needed for getImport()
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor under test only needs a Context instance.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        mic = null;
    }

    /**
     * Provides a matrix of inputs for {@link #getImport_various(String, String, Map, String)}.
     *
     * <ul>
     *   <li>Stem not present in an empty map → stem returned unchanged.</li>
     *   <li>Stem not present but map contains other entries → stem unchanged.</li>
     *   <li>Stem present in the map → mapped fully‑qualified class name returned.</li>
     *   <li>Empty string stem with an explicit mapping → mapped value returned.</li>
     *   <li>Empty string stem without a mapping → empty string returned.</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetImportCases() {
        return Stream.of(// stem, expectedResult, mapToPrepopulate, description
        Arguments.of("unknown", "unknown", Collections.emptyMap(), "Import map empty; unknown stem should be returned unchanged"), Arguments.of("foo", "foo", Map.of("bar", "com.example.Bar"), "Import map contains other entry; stem 'foo' not present → unchanged"), Arguments.of("myClass", "com.example.MyClass", Map.of("myClass", "com.example.MyClass"), "Stem present in import map → mapped value returned"), Arguments.of("", "com.example.EmptyMapping", Map.of("", "com.example.EmptyMapping"), "Empty string stem has explicit mapping → mapped value returned"), Arguments.of("", "", Collections.emptyMap(), "Empty string stem without mapping → empty string returned"));
    }

    @Test
    @DisplayName("getImport(null) should return null")
    void getImport_nullStem_returnsNull() {
        // given – nothing to arrange besides the instance created in @BeforeEach
        // when
        String result = mic.getImport(null);
        // then
        assertNull(result, "When the stem argument is null, getImport should return null");
    }

    @Test
    @DisplayName("getImport(stem) with no mapping should return the original stem")
    void getImport_noMapping_returnsStem() {
        // given
        String stem = "com.example.MyClass";
        // when
        String result = mic.getImport(stem);
        // then
        assertEquals(stem, result, "If the stem is not present in the import map, the method must return the stem unchanged");
    }

    @Test
    @DisplayName("getImport(stem) with a mapping should return the mapped fully‑qualified class name")
    void getImport_withMapping_returnsMappedValue() {
        // given
        String stem = "MyClass";
        String fqcn = "com.example.MyClass";
        // public API that populates the internal importMap
        mic.addImport(stem, fqcn);
        // when
        String result = mic.getImport(stem);
        // then
        assertEquals(fqcn, result, "When a mapping exists, getImport must return the fully‑qualified class name associated with the stem");
    }

    @Test
    @DisplayName("getImport when internal importMap is null should throw NullPointerException")
    void getImport_importMapNull_throwsNPE() throws Exception {
        // given – force the internal importMap to be null via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, null);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.getImport("anyStem"), "If importMap is null, getImport must propagate the NullPointerException");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideGetImportCases")
    @DisplayName("getImport – various stems and import‑map configurations")
    void getImport_various(String stem, String expected, Map<String, String> prepopulateMap, String description) {
        // Arrange – populate the import map using the public API
        prepopulateMap.forEach(mic::addImport);
        // Act
        String result = mic.getImport(stem);
        // Assert
        assertEquals(expected, result, () -> "Failed scenario: " + description);
    }
}
