package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

class EchoEncoder_footerBytes_Test {

    private EchoEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly necessary)
        encoder = null;
    }

    /**
     * Supplies a stream of test data: each element is an array where
     * index 0 = footer string, index 1 = expected byte array.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> footerProvider() {
        return Stream.of(// regular ASCII string
        org.junit.jupiter.params.provider.Arguments.of("simple footer", "simple footer".getBytes(StandardCharsets.UTF_8)), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", new byte[0]), // Unicode characters (Chinese)
        org.junit.jupiter.params.provider.Arguments.of("特殊字符", "特殊字符".getBytes(StandardCharsets.UTF_8)), // Emoji (surrogate pair)
        org.junit.jupiter.params.provider.Arguments.of("😀", "😀".getBytes(StandardCharsets.UTF_8)), // Whitespace, newline, carriage return, tab
        org.junit.jupiter.params.provider.Arguments.of("Line1\nLine2\r\n\tEnd", "Line1\nLine2\r\n\tEnd".getBytes(StandardCharsets.UTF_8)), // Embedded null character
        org.junit.jupiter.params.provider.Arguments.of("null\u0000char", "null\u0000char".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void footerBytes_returnsNull_whenFileFooterIsNull() {
        // given
        // package‑private field accessible because test is in same package
        encoder.fileFooter = null;
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
    }

    @Test
    void footerBytes_returnsByteArray_whenFileFooterIsSet() {
        // given
        String expectedFooter = "TestFooter";
        encoder.fileFooter = expectedFooter;
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "footerBytes() should not return null when fileFooter is set");
        assertArrayEquals(expectedFooter.getBytes(StandardCharsets.UTF_8), result, "footerBytes() should return the UTF‑8 bytes of the fileFooter string");
    }

    @ParameterizedTest(name = "[{index}] footer \"{0}\"")
    @MethodSource("footerProvider")
    void footerBytes_returnsCorrectBytes_forVariousFooters(String footer, byte[] expectedBytes) {
        // given
        encoder.fileFooter = footer;
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "Result should never be null for non‑null footer");
        assertArrayEquals(expectedBytes, result, () -> "footerBytes() returned unexpected bytes for footer: \"" + footer + "\"");
    }

    @Test
    void footerBytes_handlesLargeFooter_correctLengthAndContent() {
        // given: 10 000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        sb.append("a".repeat(10_000));
        String largeFooter = sb.toString();
        encoder.fileFooter = largeFooter;
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "Result should not be null for large footer");
        assertEquals(10_000, result.length, "Byte array length must match the number of characters for ASCII input");
        // All bytes should be the ASCII value of 'a' (0x61)
        for (byte b : result) {
            assertEquals((byte) 'a', b, "Each byte should be the ASCII value of 'a'");
        }
    }

    @Test
    void footerBytes_multipleCalls_returnEqualButDistinctArrays() {
        // given
        encoder.fileFooter = "repeat";
        // when
        byte[] firstCall = encoder.footerBytes();
        byte[] secondCall = encoder.footerBytes();
        // then
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        // Content must be equal
        assertArrayEquals(firstCall, secondCall, "Two successive calls must produce identical byte content");
        // But they must be different objects (fresh array each call)
        assertNotSame(firstCall, secondCall, "Each call should return a new byte[] instance");
    }
}
