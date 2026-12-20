package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class SerializeModelModel_getFile_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private SerializeModelModel serializeModelModel;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of SerializeModelModel for each test.
        serializeModelModel = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern consistent.
        serializeModelModel = null;
    }

    static Stream<Arguments> behaviorProvider() {
        return Stream.of(// default null already covered by a dedicated test, but we keep it here for completeness
        Arguments.of(null, null), Arguments.of("test.txt", "test.txt"), // empty string must be preserved
        Arguments.of("", ""), // explicit null assignment
        Arguments.of(null, null));
    }

    static Stream<Arguments> specialCharsProvider() {
        return Stream.of(Arguments.of("spécial_ß_文件.txt"), Arguments.of("path/with/../segments"), Arguments.of("name with spaces.txt"), // string starting with the null character
        Arguments.of("\u0000nullchar.txt"));
    }

    /**
     * Returns a readable representation of a possibly {@code null} string.
     */
    private static String toStringNullable(String s) {
        return s == null ? "null" : "\"" + s + "\"";
    }

    @Test
    @DisplayName("getFile() returns null when no file has been set")
    void getFile_returnsNullByDefault() {
        // WHEN: the getter is invoked without a prior setter call.
        String result = serializeModelModel.getFile();
        // THEN: the result should be null.
        assertNull(result, "Expected getFile() to return null when no file is set");
    }

    @Test
    @DisplayName("getFile() returns the value previously set via setFile(String)")
    void getFile_returnsValueSetBySetter() {
        // GIVEN: a specific file name.
        String expectedFile = "logs/app.log";
        // AND: the file is set on the model.
        serializeModelModel.setFile(expectedFile);
        // WHEN: the getter is invoked.
        String actualFile = serializeModelModel.getFile();
        // THEN: the returned value matches the one that was set.
        assertEquals(expectedFile, actualFile, "getFile() should return the exact value supplied to setFile()");
    }

    /**
     * Verifies that {@code getFile()} returns exactly what {@code setFile()}
     * was given, including empty strings and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] setFile({0}) → expected getFile() = {1}")
    @MethodSource("behaviorProvider")
    @DisplayName("getFile() behavior with various single setFile calls")
    void getFile_behaviorTests(String toSet, String expected) {
        serializeModelModel.setFile(toSet);
        assertEquals(expected, serializeModelModel.getFile(), () -> "After setFile(" + toStringNullable(toSet) + ") getFile() should be " + toStringNullable(expected));
    }

    @Test
    @DisplayName("Multiple setFile calls – last value wins")
    void getFile_multipleSetFile_lastWins() {
        serializeModelModel.setFile("first.txt");
        serializeModelModel.setFile("second.txt");
        assertEquals("second.txt", serializeModelModel.getFile(), "The last call to setFile should determine the value returned by getFile()");
    }

    @Test
    @DisplayName("setFile(null) followed by setFile(non‑null) – non‑null wins")
    void getFile_multipleSetFile_nullThenNonNull() {
        serializeModelModel.setFile(null);
        serializeModelModel.setFile("nonnull.txt");
        assertEquals("nonnull.txt", serializeModelModel.getFile(), "A subsequent non‑null assignment must overwrite a previous null");
    }

    @Test
    @DisplayName("Sequence setFile(\"a\"), setFile(\"\"), setFile(\"b\") – final value is \"b\"")
    void getFile_multipleSetFile_sequence() {
        serializeModelModel.setFile("a");
        serializeModelModel.setFile("");
        serializeModelModel.setFile("b");
        assertEquals("b", serializeModelModel.getFile(), "Each call to setFile should overwrite the previous value, regardless of it being empty");
    }

    @ParameterizedTest(name = "[{index}] setFile({0}) → expected getFile() = {0}")
    @MethodSource("specialCharsProvider")
    @DisplayName("getFile() preserves special characters, whitespace and null char")
    void getFile_specialCharacters(String special) {
        serializeModelModel.setFile(special);
        assertEquals(special, serializeModelModel.getFile(), () -> "getFile() must return the exact string that was set, even if it contains special characters");
    }

    @Test
    @DisplayName("getFile() correctly returns an extremely long file name")
    void getFile_extremelyLongFileName() {
        // Build a string of 2000 'a' characters (well beyond typical path lengths)
        StringBuilder sb = new StringBuilder(2000);
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String longFileName = sb.toString();
        serializeModelModel.setFile(longFileName);
        assertEquals(longFileName, serializeModelModel.getFile(), "The getter must return the full long string without truncation");
    }
}
