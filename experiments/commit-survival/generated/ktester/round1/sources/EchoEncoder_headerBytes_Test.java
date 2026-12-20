package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EchoEncoder_headerBytes_Test {

    /**
     * Instance under test.
     */
    private EchoEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        encoder = null;
    }

    /**
     * Supplies a stream of header strings for the parameterized test.
     *
     * @return stream of header values
     */
    static Stream<String> headerProvider() {
        return Stream.of(// empty string
        "", // plain ASCII
        "SimpleHeader", // spaces
        "Header with spaces", // Unicode characters (Chinese)
        "特殊字符", // Emoji and symbols
        "Emoji 🚀🔥", // very long header to test buffer handling
        "LongHeader".repeat(100));
    }

    @Test
    @DisplayName("headerBytes() returns null when fileHeader is not set")
    void headerBytesReturnsNullWhenHeaderIsNull() {
        // Given: a newly created encoder with default state (fileHeader == null)
        // When:
        byte[] result = encoder.headerBytes();
        // Then:
        assertNull(result, "headerBytes() should return null when fileHeader is null");
    }

    @Test
    @DisplayName("headerBytes() returns correct byte array when fileHeader is set")
    void headerBytesReturnsBytesWhenHeaderIsSet() {
        // Given:
        String expectedHeader = "TestHeader";
        // Direct field access is allowed because the test class resides in the same package.
        encoder.fileHeader = expectedHeader;
        // When:
        byte[] result = encoder.headerBytes();
        // Then:
        assertNotNull(result, "headerBytes() should not return null when fileHeader is set");
        assertArrayEquals(expectedHeader.getBytes(StandardCharsets.UTF_8), result, "headerBytes() should return the UTF‑8 bytes of the fileHeader string");
    }

    /**
     * Parameterized test that verifies {@link EchoEncoder#headerBytes()} works for
     * a variety of header values, including edge cases.
     *
     * @param header the header string to set before invoking {@code headerBytes()}
     */
    @ParameterizedTest(name = "headerBytes() with header=\"{0}\"")
    @MethodSource("headerProvider")
    void headerBytesParameterized(String header) {
        // Given: set the header (including empty or Unicode strings)
        encoder.fileHeader = header;
        // When:
        byte[] result = encoder.headerBytes();
        // Then:
        assertNotNull(result, "Result must not be null for non‑null header");
        assertArrayEquals(header.getBytes(StandardCharsets.UTF_8), result, () -> "Byte array does not match expected UTF‑8 bytes for header: " + header);
    }

    /**
     * Demonstrates how to set {@code fileHeader} via reflection when the field
     * is private.  The current implementation of {@code EchoEncoder} uses package‑private
     * visibility, so this test is not required for functionality but serves as an
     * example for future changes.
     */
    @Test
    @DisplayName("headerBytes() works when fileHeader is set via reflection")
    void headerBytesUsingReflection() throws Exception {
        // Given: a header string
        String expected = "ReflectiveHeader";
        // Use reflection to set the field (works even if the field becomes private later)
        Field field = EchoEncoder.class.getDeclaredField("fileHeader");
        field.setAccessible(true);
        field.set(encoder, expected);
        // When:
        byte[] result = encoder.headerBytes();
        // Then:
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "headerBytes() should return correct bytes when fileHeader is set via reflection");
    }
}