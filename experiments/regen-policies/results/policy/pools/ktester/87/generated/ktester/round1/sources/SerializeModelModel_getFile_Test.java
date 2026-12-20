package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_getFile_Test {

    private SerializeModelModel serializeModelModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        serializeModelModel = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        serializeModelModel = null;
    }

    /**
     * Supplies a stream of arguments for the parameterized test above.
     * Each argument consists of the value passed to {@code setFile} and the
     * expected result from {@code getFile}.
     */
    private static Stream<Arguments> provideFileValues() {
        return Stream.of(// Normal non‑empty path
        Arguments.of("/tmp/logback.xml", "/tmp/logback.xml"), // Empty string – should be preserved
        Arguments.of("", ""), // Explicit null – getter must reflect null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getFile() should return null when no file has been set")
    void getFileReturnsNullWhenUnset() {
        // Given: a newly constructed SerializeModelModel (setup in @BeforeEach)
        // When
        String result = serializeModelModel.getFile();
        // Then
        assertNull(result, "Expected getFile() to return null when the file property has not been set");
    }

    @Test
    @DisplayName("getFile() should return the value previously set via setFile(String)")
    void getFileReturnsValueSetBySetter() {
        // Given
        String expectedFile = "example.logback.xml";
        serializeModelModel.setFile(expectedFile);
        // When
        String actualFile = serializeModelModel.getFile();
        // Then
        assertEquals(expectedFile, actualFile, "getFile() should return the exact string that was set via setFile()");
    }

    @ParameterizedTest(name = "[{index}] setFile({0}) → expected getFile() = {1}")
    @MethodSource("provideFileValues")
    @DisplayName("getFile() reflects values set via setFile(String) – including empty and null")
    void getFileReflectsSetterValues(String input, String expected) {
        // Given: set the file property (input may be null or empty)
        serializeModelModel.setFile(input);
        // When
        String actual = serializeModelModel.getFile();
        // Then
        assertEquals(expected, actual, () -> "After setFile(" + String.valueOf(input) + "), getFile() should return " + String.valueOf(expected));
    }
}