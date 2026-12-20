package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class ImportModel_getClassName_Test {

    /**
     * Instance of the class under test.
     */
    private ImportModel importModel;

    /**
     * A small test‑specific subclass that exposes the protected {@code mirror}
     * method as public so that we can invoke it from the test suite.
     */
    private static class TestableImportModel extends ImportModel {

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ImportModel before each test to avoid state leakage.
        importModel = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector and
        // makes the intent clear for future maintainers.
        importModel = null;
    }

    /**
     * Supplies a stream of arguments: the value to set via {@code setClassName}
     * and the expected result from {@code getClassName}.
     */
    private static Stream<Arguments> provideClassNameValues() {
        return Stream.of(Arguments.of(null, null, "When no class name is set, getter should return null"), Arguments.of("MyClass", "MyClass", "Simple non‑empty string"), Arguments.of("", "", "Empty string should be stored unchanged"), Arguments.of("   ", "   ", "Whitespace‑only string should be stored unchanged"), Arguments.of(null, null, "Explicitly setting null should be reflected"));
    }

    @Test
    @DisplayName("getClassName() returns null when no class name has been set")
    void getClassName_ReturnsNull_IfNotSet() {
        // Given: a newly created ImportModel (set up in @BeforeEach)
        // When
        String result = importModel.getClassName();
        // Then
        assertNull(result, "Expected className to be null when it has not been set");
    }

    @Test
    @DisplayName("getClassName() returns the value previously set via setClassName")
    void getClassName_ReturnsValue_IfSet() {
        // Given
        String expected = "com.example.MyClass";
        importModel.setClassName(expected);
        // When
        String actual = importModel.getClassName();
        // Then
        assertEquals(expected, actual, "getClassName() should return the same value that was supplied to setClassName()");
    }

    @Test
    @DisplayName("getClassName() reflects the most recent value after multiple updates")
    void getClassName_ReflectsLatestValue_AfterMultipleSets() {
        // Given
        importModel.setClassName("first.Value");
        importModel.setClassName("second.Value");
        importModel.setClassName("final.Value");
        // When
        String result = importModel.getClassName();
        // Then
        assertEquals("final.Value", result, "getClassName() should return the latest value assigned to className");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideClassNameValues")
    @DisplayName("getClassName() returns the exact value that was set (parameterised)")
    void getClassName_ReturnsExactValue(String toSet, String expected, String description) {
        // Given
        importModel.setClassName(toSet);
        // When
        String actual = importModel.getClassName();
        // Then
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("getClassName() correctly returns a very long string")
    void getClassName_ReturnsVeryLongString() {
        // Given a 10,000‑character string
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        importModel.setClassName(longString);
        // When
        String result = importModel.getClassName();
        // Then
        assertEquals(longString, result, "The getter should return the exact long string without truncation");
    }

    @Test
    @DisplayName("getClassName() returns a string containing special characters")
    void getClassName_ReturnsSpecialCharacters() {
        // Given
        String special = "Class_123!@#";
        importModel.setClassName(special);
        // When
        String result = importModel.getClassName();
        // Then
        assertEquals(special, result, "Special characters must be preserved");
    }

    @Test
    @DisplayName("getClassName() returns a Unicode string")
    void getClassName_ReturnsUnicodeString() {
        // Given
        // Japanese characters
        String unicode = "クラス";
        importModel.setClassName(unicode);
        // When
        String result = importModel.getClassName();
        // Then
        assertEquals(unicode, result, "Unicode characters must be preserved");
    }

    @Test
    @DisplayName("mirror() copies a non‑null className from source to target")
    void mirror_CopiesNonNullClassName() {
        // Source model with a class name
        ImportModel source = new ImportModel();
        source.setClassName("MirroredClass");
        // Target model (the one we will invoke mirror on)
        TestableImportModel target = new TestableImportModel();
        // When
        target.callMirror(source);
        // Then
        assertEquals("MirroredClass", target.getClassName(), "mirror should copy the className from the source model");
    }

    @Test
    @DisplayName("mirror() copies a null className from source to target")
    void mirror_CopiesNullClassName() {
        // Source model with a null className
        // default is null; no setClassName call
        ImportModel source = new ImportModel();
        // Target model with a previously set value to ensure it gets cleared
        TestableImportModel target = new TestableImportModel();
        target.setClassName("WillBeCleared");
        // When
        target.callMirror(source);
        // Then
        assertNull(target.getClassName(), "mirror should set the target's className to null when source's className is null");
    }

    @Test
    @DisplayName("After multiple setClassName calls, the last value wins")
    void getClassName_MultipleSets_LastValueWins() {
        // Given
        importModel.setClassName("FirstValue");
        importModel.setClassName("SecondValue");
        // When
        String result = importModel.getClassName();
        // Then
        assertEquals("SecondValue", result, "The getter should return the most recently set value");
    }
}
