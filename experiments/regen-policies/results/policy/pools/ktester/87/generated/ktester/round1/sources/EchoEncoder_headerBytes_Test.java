package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.util.stream.Stream;

class EchoEncoder_headerBytes_Test {

    private EchoEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary).
        encoder = null;
    }

    @Test
    void headerBytesReturnsNullWhenFileHeaderIsNull() {
        // given
        // package‑private field, accessible from the same package
        encoder.fileHeader = null;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertNull(result, "headerBytes() should return null when fileHeader is null");
    }

    @Test
    void headerBytesReturnsCorrectBytesWhenFileHeaderIsSet() {
        // given
        String header = "TestHeader";
        encoder.fileHeader = header;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(header.getBytes(Charset.defaultCharset()), result, "headerBytes() should return the bytes of the fileHeader string using the platform default charset");
    }

    @Test
    void headerBytesReturnsEmptyArrayWhenFileHeaderIsEmptyString() {
        // given
        encoder.fileHeader = "";
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertNotNull(result, "Result should not be null for an empty string");
        assertEquals(0, result.length, "Resulting byte array should have length 0 for an empty fileHeader");
    }

    @Test
    void headerBytesHandlesUnicodeCharactersCorrectly() {
        // given
        // Japanese greeting
        String unicode = "こんにちは";
        encoder.fileHeader = unicode;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(unicode.getBytes(Charset.defaultCharset()), result, "headerBytes() must return the exact platform‑encoded bytes for Unicode strings");
    }

    @Test
    void headerBytesReturnsNewArrayOnEachInvocation() {
        // given
        String constant = "repeat";
        encoder.fileHeader = constant;
        // when
        byte[] first = encoder.headerBytes();
        byte[] second = encoder.headerBytes();
        // then
        assertArrayEquals(first, second, "Two invocations should produce equal content");
        assertNotSame(first, second, "Each call must return a fresh byte[] instance");
    }

    @Test
    void headerBytesUnaffectedByLaterModificationOfFileHeader() {
        // given
        encoder.fileHeader = "initial";
        byte[] captured = encoder.headerBytes();
        // when
        encoder.fileHeader = "changed";
        byte[] afterChange = encoder.headerBytes();
        // then
        assertArrayEquals("initial".getBytes(Charset.defaultCharset()), captured, "Captured array must represent the original header");
        assertArrayEquals("changed".getBytes(Charset.defaultCharset()), afterChange, "Subsequent call must reflect the updated header");
    }

    @Test
    void headerBytesPreservesEmbeddedNullCharacter() {
        // given
        // "ab\u0000cd" -> a, b, null byte, c, d
        encoder.fileHeader = "ab\u0000cd";
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertEquals(5, result.length, "Length should be 5 (including the embedded null)");
        assertEquals((byte) 'a', result[0]);
        assertEquals((byte) 'b', result[1]);
        assertEquals((byte) 0, result[2], "Third byte must be the null character (0)");
        assertEquals((byte) 'c', result[3]);
        assertEquals((byte) 'd', result[4]);
    }

    @Test
    void headerBytesHandlesSurrogatePairEmoji() {
        // given
        // U+1F600
        String emoji = "😀";
        encoder.fileHeader = emoji;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(emoji.getBytes(Charset.defaultCharset()), result, "Byte array must match the platform‑encoded bytes of the emoji");
    }

    @Test
    void headerBytesWithPlatformLineSeparator() {
        // given
        String lineSep = System.lineSeparator();
        encoder.fileHeader = lineSep;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertArrayEquals(lineSep.getBytes(Charset.defaultCharset()), result, "Result should be the exact byte representation of the platform line separator");
    }

    @Test
    void headerBytesHandlesVeryLongString() {
        // given
        int length = 10_000;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('x');
        }
        String longString = sb.toString();
        encoder.fileHeader = longString;
        // when
        byte[] result = encoder.headerBytes();
        // then
        assertEquals(length, result.length, "Byte array length must match the length of the input string");
        assertArrayEquals(longString.getBytes(Charset.defaultCharset()), result, "Content of the byte array must exactly match the original string's bytes");
    }
}
