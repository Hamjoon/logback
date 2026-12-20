package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class FileExistsPropertyDefiner_setPath_Test {

    /**
     * Instance of the class under test.
     */
    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        definer = new FileExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        definer = null;
    }

    static Stream<Arguments> behaviorCases() {
        return Stream.of(// absolute path
        Arguments.of("/var/log/app.log", "/var/log/app.log"), // relative path
        Arguments.of("relative/path/to/file.txt", "relative/path/to/file.txt"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace‑only string
        Arguments.of("   ", "   "), // Windows style path (escaped backslashes)
        Arguments.of("C:\\Program Files\\App\\config.properties", "C:\\Program Files\\App\\config.properties"), // Very long path
        Arguments.of("a/very/long/path/that/contains/many/segments/and/characters/just/to/test/the/limits/of/the/setPath/implementation/which/should/not/fail", "a/very/long/path/that/contains/many/segments/and/characters/just/to/test/the/limits/of/the/setPath/implementation/which/should/not/fail"));
    }

    static Stream<Arguments> whitespaceCases() {
        return Stream.of(Arguments.of("  leadingSpace.txt", "  leadingSpace.txt"), Arguments.of("trailingSpace.log  ", "trailingSpace.log  "));
    }

    static Stream<Arguments> controlCharCases() {
        return Stream.of(Arguments.of("line1\nline2.txt", "line1\nline2.txt"), Arguments.of("tab\tseparated.cfg", "tab\tseparated.cfg"));
    }

    static Stream<Arguments> unicodeCases() {
        return Stream.of(Arguments.of("配置/文件/例子.txt", "配置/文件/例子.txt"), Arguments.of("logs/🚀_launch.log", "logs/🚀_launch.log"));
    }

    static Stream<Arguments> rawPathCases() {
        return Stream.of(Arguments.of("a/b/../c/./d.txt", "a/b/../c/./d.txt"), Arguments.of("////multiple///slashes///file.log", "////multiple///slashes///file.log"));
    }

    @Test
    @DisplayName("setPath should store the provided value")
    void setPathStoresValue() {
        // given
        String expectedPath = "some/relative/path.txt";
        // when
        definer.setPath(expectedPath);
        // then
        // The class provides a public getter, so we verify via it.
        assertEquals(expectedPath, definer.getPath(), "The path returned by getPath() should match the value passed to setPath()");
    }

    @Test
    @DisplayName("setPath should accept null values")
    void setPathAcceptsNull() {
        // given
        String expectedPath = null;
        // when
        definer.setPath(expectedPath);
        // then
        assertNull(definer.getPath(), "When null is passed to setPath(), getPath() should return null");
    }

    @ParameterizedTest(name = "[{index}] setPath(''{0}'') → getPath() = ''{1}''")
    @MethodSource("behaviorCases")
    @DisplayName("setPath stores various path strings unchanged")
    void setPathStoresVariousValues(String inputPath, String expectedPath) {
        // when
        definer.setPath(inputPath);
        // then
        if (expectedPath == null) {
            assertNull(definer.getPath(), "Expected getPath() to return null when null is supplied");
        } else {
            assertEquals(expectedPath, definer.getPath(), "The getter should return the exact string passed to setPath()");
        }
    }

    @Test
    @DisplayName("setPath called twice should keep the latest value")
    void setPathMultipleAssignments() {
        // first assignment
        definer.setPath("first/value");
        assertEquals("first/value", definer.getPath(), "Initial value should be stored correctly");
        // second assignment overwrites the first
        definer.setPath("second/value/overwrites");
        assertEquals("second/value/overwrites", definer.getPath(), "After a second call, getPath() must return the most recent value");
    }

    @ParameterizedTest(name = "[{index}] setPath(''{0}'') preserves whitespace")
    @MethodSource("whitespaceCases")
    @DisplayName("setPath must preserve leading and trailing spaces")
    void setPathPreservesWhitespace(String inputPath, String expectedPath) {
        definer.setPath(inputPath);
        assertEquals(expectedPath, definer.getPath(), "Whitespace at the edges must not be trimmed");
    }

    @ParameterizedTest(name = "[{index}] setPath(''{0}'') keeps control chars")
    @MethodSource("controlCharCases")
    @DisplayName("setPath must keep embedded newline and tab characters")
    void setPathKeepsControlCharacters(String inputPath, String expectedPath) {
        definer.setPath(inputPath);
        assertEquals(expectedPath, definer.getPath(), "Control characters should be stored unchanged");
    }

    @ParameterizedTest(name = "[{index}] setPath(''{0}'') preserves Unicode/emoji")
    @MethodSource("unicodeCases")
    @DisplayName("setPath must handle non‑ASCII characters")
    void setPathHandlesUnicodeAndEmoji(String inputPath, String expectedPath) {
        definer.setPath(inputPath);
        assertEquals(expectedPath, definer.getPath(), "Unicode and emoji characters must be retained");
    }

    @Test
    @DisplayName("setPath accepts a file‑URL style path")
    void setPathAcceptsFileUrlStyle() {
        String urlPath = "file:///var/tmp/app.log";
        definer.setPath(urlPath);
        assertEquals(urlPath, definer.getPath(), "URL‑style path should be stored exactly as supplied");
    }

    @Test
    @DisplayName("setPath preserves an embedded null character")
    void setPathPreservesNullCharacter() {
        // Java string containing a NUL character (\u0000)
        String pathWithNull = "null\u0000char.txt";
        definer.setPath(pathWithNull);
        assertEquals(pathWithNull, definer.getPath(), "Embedded null character must not truncate the stored string");
    }

    @ParameterizedTest(name = "[{index}] setPath(''{0}'') keeps raw path")
    @MethodSource("rawPathCases")
    @DisplayName("setPath must not normalise dot segments or collapse slashes")
    void setPathKeepsRawPath(String inputPath, String expectedPath) {
        definer.setPath(inputPath);
        assertEquals(expectedPath, definer.getPath(), "The raw path string should be preserved verbatim");
    }
}
