package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileHeader_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates a fresh instance for each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee isolation between tests
        encoder = null;
    }

    /**
     * Supplies the different combinations of input header values and the
     * expected result returned by {@code getFileHeader()}.
     */
    private static Stream<Arguments> fileHeaderProvider() {
        return Stream.of(// Regular header containing a line separator
        arguments("MyHeader" + CoreConstants.LINE_SEPARATOR, "MyHeader" + CoreConstants.LINE_SEPARATOR), // Empty string header
        arguments("", ""), // Explicit null header
        arguments(null, null));
    }

    @Test
    @DisplayName("getFileHeader() returns null when no header has been set")
    void getFileHeader_returnsNullByDefault() {
        // Given – a freshly created encoder (setup in @BeforeEach)
        // When
        String header = encoder.getFileHeader();
        // Then
        assertNull(header, "File header should be null before any call to setFileHeader()");
    }

    @Test
    @DisplayName("getFileHeader() returns the value previously set via setFileHeader()")
    void getFileHeader_returnsValueAfterSet() {
        // Given
        String expectedHeader = "My custom header";
        // When
        encoder.setFileHeader(expectedHeader);
        String actualHeader = encoder.getFileHeader();
        // Then
        assertEquals(expectedHeader, actualHeader, "File header returned by getFileHeader() should match the value set by setFileHeader()");
    }

    @Test
    @DisplayName("getFileHeader() correctly returns an empty string when set to empty")
    void getFileHeader_returnsEmptyStringWhenSetToEmpty() {
        // Given
        String expectedHeader = "";
        // When
        encoder.setFileHeader(expectedHeader);
        String actualHeader = encoder.getFileHeader();
        // Then
        assertEquals(expectedHeader, actualHeader, "File header should be an empty string when set to an empty string");
    }

    @Test
    @DisplayName("getFileHeader() returns null after being explicitly set to null")
    void getFileHeader_returnsNullWhenSetToNull() {
        // Given
        encoder.setFileHeader(null);
        // When
        String actualHeader = encoder.getFileHeader();
        // Then
        assertNull(actualHeader, "File header should be null after calling setFileHeader(null)");
    }

    /**
     * Parameterized test that verifies {@code getFileHeader()} returns exactly the
     * value previously supplied to {@code setFileHeader()}, including empty
     * strings and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] setFileHeader = {0} → expected = {1}")
    @MethodSource("fileHeaderProvider")
    @DisplayName("getFileHeader() returns the value set via setFileHeader()")
    void getFileHeader_returnsSetValue(String fileHeaderInput, String expected) {
        // When
        encoder.setFileHeader(fileHeaderInput);
        String actual = encoder.getFileHeader();
        // Then
        assertEquals(expected, actual, "File header returned by getFileHeader() should match the value set by setFileHeader()");
    }

    @Test
    @DisplayName("Changing charset after setting fileHeader does not affect the stored header")
    void getFileHeader_unchangedWhenCharsetChanged() {
        // Given
        String header = "HeaderBefore";
        encoder.setFileHeader(header);
        // When – change an unrelated property
        encoder.setCharset(Charset.forName("UTF-8"));
        String actual = encoder.getFileHeader();
        // Then
        assertEquals(header, actual, "File header should remain unchanged after modifying the charset");
    }
}