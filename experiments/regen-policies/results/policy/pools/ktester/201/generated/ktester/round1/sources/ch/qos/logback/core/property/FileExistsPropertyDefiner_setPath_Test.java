package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_setPath_Test {

    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        definer = new FileExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        definer = null;
    }

    @Test
    void setPath_assignsValueCorrectly() {
        // GIVEN
        String expectedPath = "/tmp/somefile.txt";
        // WHEN
        definer.setPath(expectedPath);
        // THEN
        assertEquals(expectedPath, definer.getPath(), "The path set via setPath should be returned by getPath");
    }

    @Test
    void setPath_allowsNullValue() {
        // GIVEN
        String expectedPath = null;
        // WHEN
        definer.setPath(expectedPath);
        // THEN
        assertNull(definer.getPath(), "Setting a null path should result in a null value from getPath");
    }

    /**
     * Parameterized test covering a variety of path strings, including empty,
     * whitespace, relative and absolute paths. The expectation is that the exact
     * string passed to {@code setPath} is returned unchanged by {@code getPath}.
     */
    @ParameterizedTest(name = "setPath(''{0}'') should return ''{0}''")
    @CsvSource({ // empty string
    "'', ''", // whitespace only
    "'   ', '   '", "'/var/log/app.log', '/var/log/app.log'", "'relative/path/to/file', 'relative/path/to/file'", "'C:\\\\temp\\\\file.txt', 'C:\\\\temp\\\\file.txt'", "'/tmp/space in name.txt', '/tmp/space in name.txt'" })
    void setPath_variousInputs_returnSameValue(String inputPath, String expectedPath) {
        // WHEN
        definer.setPath(inputPath);
        // THEN
        assertEquals(expectedPath, definer.getPath(), "getPath should return exactly the value supplied to setPath");
    }

    /**
     * Ensure that subsequent calls to {@code setPath} overwrite the previous value.
     */
    @Test
    void setPath_multipleCalls_lastValueWins() {
        // GIVEN
        String firstPath = "/tmp/first.txt";
        String secondPath = "/tmp/second.txt";
        // WHEN
        definer.setPath(firstPath);
        definer.setPath(secondPath);
        // THEN
        assertEquals(secondPath, definer.getPath(), "The last call to setPath should determine the stored path");
    }
}