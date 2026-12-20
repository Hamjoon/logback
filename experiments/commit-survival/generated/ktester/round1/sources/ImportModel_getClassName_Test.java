package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ImportModel_getClassName_Test {

    private ImportModel importModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse
        importModel = null;
    }

    /**
     * Provides test data for the single‑set {@code setClassName → getClassName}
     * cases.  Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – used only for readability in the source code</li>
     *   <li>value to pass to {@code setClassName}</li>
     *   <li>expected result from {@code getClassName} (null or a String)</li>
     * </ul>
     */
    private static Stream<Arguments> singleSetProvider() {
        return Stream.of(// default (already covered by shouldReturnNullWhenClassNameNotSet)
        Arguments.of("null (explicit)", null, null), Arguments.of("empty string", "", ""), Arguments.of("whitespace only", "   ", "   "), Arguments.of("long complex string", "A_Very_Long_Class_Name_With_1234567890_And_Special_Chars_!@#$%^&*()", "A_Very_Long_Class_Name_With_1234567890_And_Special_Chars_!@#$%^&*()"), Arguments.of("leading and trailing spaces", "   leading and trailing   ", "   leading and trailing   "), Arguments.of("newline and tab characters", "\n\tClass\n", "\n\tClass\n"), Arguments.of("Unicode characters with emoji", "类名😊", "类名😊"));
    }

    @Test
    void shouldReturnClassNameWhenSet() {
        // given
        String expectedClassName = "com.example.MyClass";
        importModel.setClassName(expectedClassName);
        // when
        String actualClassName = importModel.getClassName();
        // then
        assertEquals(expectedClassName, actualClassName);
    }

    @Test
    void shouldReturnNullWhenClassNameNotSet() {
        // given: no className is set (default is null)
        // when
        String actualClassName = importModel.getClassName();
        // then
        assertNull(actualClassName);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleSetProvider")
    void shouldReturnProvidedValueAfterSet(String description, String toSet, String expected) {
        // given
        importModel.setClassName(toSet);
        // when
        String actual = importModel.getClassName();
        // then
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    @Test
    void shouldReturnMostRecentValueWhenSetMultipleTimes() {
        // given
        importModel.setClassName("FirstValue");
        // the most recent assignment
        importModel.setClassName("SecondValue");
        // when
        String actual = importModel.getClassName();
        // then
        assertEquals("SecondValue", actual, "Getter should return the latest value after multiple setClassName calls");
    }

    @Test
    void shouldReturnNonNullAfterNullThenNonNull() {
        // given: first set to null, then to a non‑null value
        importModel.setClassName(null);
        importModel.setClassName("NonNullAfterNull");
        // when
        String actual = importModel.getClassName();
        // then
        assertEquals("NonNullAfterNull", actual, "Getter should reflect the non‑null value set after a null assignment");
    }

    @Test
    void shouldReturnNullWhenNonNullFollowedByNull() {
        // given: set a non‑null value, then explicitly reset to null
        importModel.setClassName("Temp");
        importModel.setClassName(null);
        // when
        String actual = importModel.getClassName();
        // then
        assertNull(actual, "Getter should return null after a non‑null value is overwritten with null");
    }
}
