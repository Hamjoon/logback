package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportModel_setClassName_Test {

    private ImportModel importModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh ImportModel instance before each test
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance after each test
        importModel = null;
    }

    private static Stream<String> typicalCases() {
        return Stream.of(// regular fully‑qualified name
        "com.example.MyClass", // empty string
        "", // null value
        null, // long string
        "aVeryLongClassNameThatExceedsTypicalLengthsAndContainsNumbers1234567890");
    }

    private static Stream<String> additionalCases() {
        return Stream.of(// whitespace only
        "   ", // newline character
        "Line1\nLine2", // Unicode characters
        "クラス名", // leading/trailing spaces
        "  com.example.MyClass  ", // special characters $ _ -
        "com.example.MyClass$Inner_Class-1", // single dot
        ".", // starts with a digit
        "123InvalidClassName");
    }

    @Test
    void setClassName_assignsValueCorrectly() {
        // GIVEN
        String expectedClassName = "com.example.MyClass";
        // WHEN
        importModel.setClassName(expectedClassName);
        // THEN
        assertEquals(expectedClassName, importModel.getClassName(), "The className field should be set to the value provided to setClassName");
    }

    /**
     * Typical usage and edge‑case values.
     *
     * Verifies that the setter stores the exact value supplied,
     * including empty strings, null and very long strings.
     */
    @ParameterizedTest(name = "[{index}] setClassName({0}) → getClassName() = {0}")
    @MethodSource("typicalCases")
    void setClassName_typicalValues(String input) {
        // WHEN
        importModel.setClassName(input);
        // THEN
        assertEquals(input, importModel.getClassName(), "The className field should be set to the value provided to setClassName");
    }

    /**
     * Additional edge‑cases: whitespace, control characters, Unicode,
     * leading/trailing spaces, special characters, minimal strings,
     * and strings that do not obey Java identifier rules.
     */
    @ParameterizedTest(name = "[{index}] setClassName({0}) → getClassName() = {0}")
    @MethodSource("additionalCases")
    void setClassName_additionalValues(String input) {
        // WHEN
        importModel.setClassName(input);
        // THEN
        assertEquals(input, importModel.getClassName(), "The className field should store the exact string supplied, without trimming or alteration");
    }

    @Test
    void setClassName_idempotence() {
        // GIVEN
        String duplicateValue = "duplicate";
        // WHEN – first call
        importModel.setClassName(duplicateValue);
        // WHEN – second call with the same value
        importModel.setClassName(duplicateValue);
        // THEN
        assertEquals(duplicateValue, importModel.getClassName(), "Calling setClassName twice with the same value should leave the stored value unchanged");
    }
}
