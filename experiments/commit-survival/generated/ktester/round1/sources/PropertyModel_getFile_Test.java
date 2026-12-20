package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class PropertyModel_getFile_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a new PropertyModel with default (null) fields.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the reference to help GC and avoid accidental reuse.
        propertyModel = null;
    }

    /**
     * Supplies a range of values (including null, empty, whitespace,
     * Windows/Unix paths and Unicode characters) to verify that
     * {@link PropertyModel#getFile()} returns them unchanged.
     */
    private static Stream<Arguments> provideSingleSetValues() {
        return Stream.of(// default case already covered by a dedicated test, but kept for completeness
        Arguments.of(null, null), Arguments.of("config.xml", "config.xml"), Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of("C:\\\\path\\\\to\\\\file.log", "C:\\\\path\\\\to\\\\file.log"), Arguments.of("/var/log/app.log", "/var/log/app.log"), Arguments.of("特殊字符文件名.txt", "特殊字符文件名.txt"));
    }

    /**
     * Supplies pairs of values where the second call to {@code setFile}
     * should overwrite the first.
     */
    private static Stream<Arguments> provideOverwriteValues() {
        return Stream.of(Arguments.of("first.txt", "second.txt"), Arguments.of("same.txt", "same.txt"));
    }

    @Test
    void getFile_ShouldReturnNull_WhenFileNotSet() {
        // WHEN: the getter is invoked without prior modification.
        String actual = propertyModel.getFile();
        // THEN: the default value is null.
        assertNull(actual, "Expected file to be null when not set");
    }

    @Test
    void getFile_ShouldReturnValue_AfterSetFileIsCalled() {
        // GIVEN: a specific file name.
        String expectedFile = "config/logback.xml";
        // AND: the file attribute is set.
        propertyModel.setFile(expectedFile);
        // WHEN: the getter is invoked.
        String actual = propertyModel.getFile();
        // THEN: it returns the value that was set.
        assertEquals(expectedFile, actual, "Getter should return the value set via setFile");
    }

    @Test
    void getFile_ShouldReturnEmptyString_WhenSetToEmpty() {
        // GIVEN: an empty string is set as the file value.
        propertyModel.setFile("");
        // WHEN: the getter is invoked.
        String actual = propertyModel.getFile();
        // THEN: the getter returns the empty string (not null).
        assertEquals("", actual, "Getter should return the empty string that was set");
    }

    @Test
    void getFile_ShouldReturnNull_WhenSetToNull() {
        // GIVEN: the file attribute is explicitly set to null.
        propertyModel.setFile(null);
        // WHEN: the getter is invoked.
        String actual = propertyModel.getFile();
        // THEN: the getter returns null.
        assertNull(actual, "Getter should return null when setFile(null) is called");
    }

    @ParameterizedTest(name = "{index}: setFile({0}) → getFile() = {1}")
    @MethodSource("provideSingleSetValues")
    void getFile_ShouldReturnExpectedValue_AfterSetFile(String input, String expected) {
        // GIVEN: the file attribute is set to the supplied value (may be null or empty).
        propertyModel.setFile(input);
        // WHEN: the getter is invoked.
        String actual = propertyModel.getFile();
        // THEN: it returns exactly the value that was set.
        assertEquals(expected, actual, () -> "Getter should return the value set via setFile; expected: <" + expected + ">");
    }

    @ParameterizedTest(name = "{index}: setFile({0}) then setFile({1}) → getFile() = {1}")
    @MethodSource("provideOverwriteValues")
    void getFile_ShouldReturnLastSetValue_WhenOverwritten(String first, String second) {
        // GIVEN: first value is set.
        propertyModel.setFile(first);
        // AND: second value overwrites the first.
        propertyModel.setFile(second);
        // WHEN: the getter is invoked.
        String actual = propertyModel.getFile();
        // THEN: it returns the last value that was set.
        assertEquals(second, actual, () -> "After overwriting, getFile() should return the most recent value");
    }
}
