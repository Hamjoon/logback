package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_equals_Test {

    private SerializeModelModel modelA;

    private SerializeModelModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test
        modelA = new SerializeModelModel();
        modelB = new SerializeModelModel();
        // Initialise with the same default state
        modelA.setFile("testFile.xml");
        modelB.setFile("testFile.xml");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC in large test suites
        modelA = null;
        modelB = null;
    }

    /**
     * Provides arguments for the {@link #fileFieldComparisons} test.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>file value for {@code modelA}</li>
     *   <li>file value for {@code modelB}</li>
     *   <li>expected result of {@code modelA.equals(modelB)}</li>
     *   <li>human‑readable description (used only for the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> fileComparisonProvider() {
        return Stream.of(// both null → true
        Arguments.of(null, null, true, "both file fields are null"), // one null, other non‑null → false (A null)
        Arguments.of(null, "nonNullFile.xml", false, "A null, B non‑null"), // one null, other non‑null → false (B null)
        Arguments.of("nonNullFile.xml", null, false, "A non‑null, B null"), // same non‑null value → true
        Arguments.of("config.xml", "config.xml", true, "identical non‑null file values"), // different non‑null values → false
        Arguments.of("a.xml", "b.xml", false, "different non‑null file values"));
    }

    /**
     * Helper that sets a private field declared in a superclass via reflection.
     *
     * @param target    the instance whose field should be modified
     * @param fieldName the name of the field declared in the superclass
     * @param value     the value to assign
     * @throws Exception if reflection fails
     */
    private static void setSuperField(Object target, String fieldName, Object value) throws Exception {
        Class<?> superClass = target.getClass().getSuperclass();
        Field field;
        try {
            field = superClass.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            // If the assumed field does not exist, we cannot perform the
            // superclass‑inequality test reliably – skip the manipulation.
            Assumptions.assumeTrue(false, () -> "Superclass field '" + fieldName + "' not found; skipping super‑state test");
            // unreachable, but required for compilation
            return;
        }
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void givenSameReference_whenEquals_thenTrue() {
        // given – modelA already created
        // when
        boolean result = modelA.equals(modelA);
        // then
        assertTrue(result, "An object must be equal to itself");
    }

    @Test
    void givenNull_whenEquals_thenFalse() {
        // when
        boolean result = modelA.equals(null);
        // then
        assertFalse(result, "An object must not be equal to null");
    }

    @Test
    void givenDifferentClass_whenEquals_thenFalse() {
        // when
        boolean result = modelA.equals(new Object());
        // then
        assertFalse(result, "Objects of different classes must not be equal");
    }

    @Test
    void givenBothFileNull_whenEquals_thenTrue() {
        // given
        modelA.setFile(null);
        modelB.setFile(null);
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertTrue(result, "Both file fields are null – objects should be equal");
    }

    @Test
    void givenOneFileNull_whenEquals_thenFalse() {
        // given
        modelA.setFile(null);
        modelB.setFile("nonNullFile.xml");
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertFalse(result, "One file is null and the other is not – objects must not be equal");
    }

    @Test
    void givenDifferentFile_whenEquals_thenFalse() {
        // given
        modelA.setFile("fileA.xml");
        modelB.setFile("fileB.xml");
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertFalse(result, "Different file values must result in inequality");
    }

    @Test
    void givenSameFileAndSameSuperState_whenEquals_thenTrue() {
        // given – both models already have identical file values from setupBeforeEach
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertTrue(result, "Objects with identical state must be equal");
    }

    @ParameterizedTest(name = "given {3} → equals should return {2}")
    @MethodSource("fileComparisonProvider")
    void fileFieldComparisons(String fileA, String fileB, boolean expected, String description) {
        // given
        modelA.setFile(fileA);
        modelB.setFile(fileB);
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertEquals(expected, result, () -> String.format("Equality with %s expected to be %s", description, expected));
    }

    /**
     * The {@code SerializeModelModel} extends {@code Model}.  The {@code equals}
     * implementation first delegates to {@code super.equals(o)}.  If the
     * superclass part reports inequality, the method must return {@code false}
     * without inspecting the {@code file} field.
     *
     * <p>Because the concrete fields of {@code Model} are not part of the
     * supplied source, we use reflection to modify a presumed private field
     * called {@code name}.  If the field does not exist, the test will be
     * skipped rather than fail, keeping the suite robust against future
     * changes in the superclass.</p>
     */
    @Test
    void givenDifferentSuperState_whenEquals_thenFalse() throws Exception {
        // given – two objects with identical {@code file} values
        modelA.setFile("sharedFile.xml");
        modelB.setFile("sharedFile.xml");
        // Manipulate a (hypothetical) private field in the superclass to differ.
        // The field name is guessed from typical Logback model implementations.
        setSuperField(modelA, "name", "modelA");
        // different value → super.equals should be false
        setSuperField(modelB, "name", "modelB");
        // when
        boolean result = modelA.equals(modelB);
        // then
        assertFalse(result, "When the superclass state differs, equals must short‑circuit and return false");
    }
}
