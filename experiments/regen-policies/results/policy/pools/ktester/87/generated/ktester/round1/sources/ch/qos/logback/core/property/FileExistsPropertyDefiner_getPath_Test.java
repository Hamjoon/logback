package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_getPath_Test {

    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        definer = new FileExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly necessary but keeps the pattern consistent.
        definer = null;
    }

    private static Stream<Arguments> provideSingleValueCases() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // long Windows‑style path
        Arguments.of("C:\\very\\long\\path\\to\\some\\deeply\\nested\\directory\\structure\\file.log"), // Unicode characters
        Arguments.of("C:\\path\\with\\unicode\\файл.log"), // special symbols
        Arguments.of("C:\\path\\with\\special\\!@#$%^&*()_+{}|:\"<>?.txt"), // spaces and a tab character (escaped as literal tab)
        Arguments.of("C:\\path\\with\\spaces and tabs\\\tfile.txt"), // newline inside the string
        Arguments.of("line1\nline2"), // leading and trailing spaces
        Arguments.of("   leading and trailing spaces   "), // relative path
        Arguments.of("./relative/path/to/file"), // URI‑style path
        Arguments.of("file:///tmp/file.txt"));
    }

    @Test
    @DisplayName("getPath() returns null when no path has been set")
    void getPathReturnsNullByDefault() {
        // Given: a newly constructed FileExistsPropertyDefiner (setup in @BeforeEach)
        // When
        String actualPath = definer.getPath();
        // Then
        assertNull(actualPath, "Expected path to be null before any call to setPath()");
    }

    @Test
    @DisplayName("getPath() returns the value previously set via setPath(String)")
    void getPathReturnsValueSetBySetter() {
        // Given
        String expectedPath = "/tmp/somefile.log";
        definer.setPath(expectedPath);
        // When
        String actualPath = definer.getPath();
        // Then
        assertEquals(expectedPath, actualPath, "getPath() should return the exact string that was supplied to setPath()");
    }

    @ParameterizedTest(name = "{index}: setPath({0}) → getPath() = {0}")
    @MethodSource("provideSingleValueCases")
    @DisplayName("getPath() returns the exact value supplied to setPath()")
    void getPathReturnsExactValue(String input) {
        // Given
        definer.setPath(input);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(input, actual, "getPath() should return the exact string that was supplied to setPath()");
    }

    @Test
    @DisplayName("getPath() returns null after setPath(null)")
    void getPathReturnsNullAfterSettingNull() {
        // Given
        definer.setPath(null);
        // When
        String actual = definer.getPath();
        // Then
        assertNull(actual, "Expected getPath() to return null after setPath(null)");
    }

    @Test
    @DisplayName("getPath() reflects the most recent value after multiple setPath calls")
    void getPathReflectsMostRecentValue() {
        // Given: first value
        definer.setPath("first/value/path.log");
        // Overwrite with second value
        definer.setPath("second/value/path.log");
        // When
        String actual = definer.getPath();
        // Then
        assertEquals("second/value/path.log", actual, "getPath() should return the latest value set via setPath()");
    }
}