package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EchoEncoder_headerBytes_Test {

    /**
     * Instance under test
     */
    private EchoEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks into the next test.
        encoder = null;
    }

    /**
     * --------------------------------------------------------------------- *
     */
    static Stream<Arguments> headerBytesProvider() {
        return Stream.of(// empty string → empty byte array
        Arguments.of("", new byte[] {}), // plain ASCII
        Arguments.of("Hello", new byte[] { 72, 101, 108, 108, 111 }), // single Unicode character (U+2622 RADIOACTIVE SIGN)
        // 226,152,130
        Arguments.of("☢", new byte[] { (byte) 0xE2, (byte) 0x98, (byte) 0xA2 }), // mixed ASCII + Unicode
        Arguments.of("Hello, ☢!", new byte[] { 72, 101, 108, 108, 111, 44, 32, (byte) 0xE2, (byte) 0x98, (byte) 0xA2, // [72,101,108,108,111,44,32,226,152,130,33]
        33 }), // emoji (U+1F600 GRINNING FACE)
        Arguments.of("😀", new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, // 240,159,152,128
        (byte) 0x80 }), // newline character
        Arguments.of("\n", new byte[] { 10 }), // NUL character
        Arguments.of("\u0000", new byte[] { 0 }), // Chinese character "汉" (U+6C49)
        Arguments.of("汉", new byte[] { (byte) 0xE6, (byte) 0xB5, // 230,181,139
        (byte) 0x8B }), // leading and trailing spaces
        Arguments.of("  hello  ", new byte[] { 32, 32, 104, 101, 108, 108, 111, 32, 32 }));
    }

    @Test
    void headerBytes_returnsNullWhenFileHeaderIsNull() {
        // GIVEN: a newly created encoder whose fileHeader field is null (default)
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNull(result, "headerBytes() should return null when fileHeader is null");
    }

    @Test
    void headerBytes_returnsBytesOfFileHeaderWhenNotNull() {
        // GIVEN
        String expectedHeader = "Logback Header";
        // fileHeader has package‑private visibility, so we can set it directly.
        encoder.fileHeader = expectedHeader;
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "headerBytes() should not return null when fileHeader is set");
        assertArrayEquals(expectedHeader.getBytes(), result, "headerBytes() should return the exact byte representation of fileHeader");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @ParameterizedTest(name = "headerBytes with fileHeader=\"{0}\"")
    @MethodSource("headerBytesProvider")
    void headerBytes_returnsExpectedBytes(String fileHeader, byte[] expected) {
        // GIVEN
        encoder.fileHeader = fileHeader;
        // WHEN
        byte[] result = encoder.headerBytes();
        // THEN
        assertNotNull(result, "Result should never be null for a non‑null fileHeader");
        assertArrayEquals(expected, result, () -> "Unexpected byte representation for fileHeader: \"" + fileHeader + "\"");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void headerBytes_returnsNewArrayEachCall() {
        // GIVEN
        encoder.fileHeader = "test";
        // WHEN
        byte[] first = encoder.headerBytes();
        byte[] second = encoder.headerBytes();
        // THEN
        assertNotSame(first, second, "Each invocation of headerBytes() should produce a distinct byte[] instance");
        assertArrayEquals(first, second, "Even though the instances differ, their contents must be identical");
    }
}
