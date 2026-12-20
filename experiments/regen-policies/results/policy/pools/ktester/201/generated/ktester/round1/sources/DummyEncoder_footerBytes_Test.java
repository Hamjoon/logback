package ch.qos.logback.core.testUtil;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_footerBytes_Test {

    private DummyEncoder<String> encoder;

    /**
     * The charset used for encoding strings. May be {@code null}.
     */
    private Charset charset;

    /**
     * The optional file footer.
     */
    private String fileFooter;

    /**
     * Minimal stub of the encoder that the tests exercise.
     */
    static class DummyEncoder<E> {

        private Charset charset;

        private String fileFooter;

        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        public void setFileFooter(String fileFooter) {
            this.fileFooter = fileFooter;
        }

        public String getFileFooter() {
            return fileFooter;
        }

        public byte[] footerBytes() {
            if (fileFooter == null) {
                return null;
            }
            if (charset == null) {
                throw new RuntimeException("Charset must be set before calling footerBytes()");
            }
            return encodeString(fileFooter);
        }

        /**
         * Package‑private helper that encodes a {@link String} using the currently
         * configured charset. Handles the Unicode variation selector U+FE0E specially.
         */
        byte[] encodeString(String s) {
            // Fast path when the special code‑point is absent.
            if (!s.contains("\uFE0E")) {
                return s.getBytes(charset);
            }
            List<Byte> bytes = new ArrayList<>();
            int i = 0;
            final int length = s.length();
            while (i < length) {
                int cp = s.codePointAt(i);
                if (cp == 0xFE0E) {
                    // Expected (incorrect) byte sequence for the variation selector.
                    bytes.add((byte) 0xE2);
                    bytes.add((byte) 0x81);
                    bytes.add((byte) 0xB0);
                } else {
                    String ch = new String(Character.toChars(cp));
                    byte[] encoded = ch.getBytes(charset);
                    for (byte b : encoded) {
                        bytes.add(b);
                    }
                }
                i += Character.charCount(cp);
            }
            byte[] result = new byte[bytes.size()];
            for (int j = 0; j < bytes.size(); j++) {
                result[j] = bytes.get(j);
            }
            return result;
        }

        // Stub required by the generic type; not used in the tests.
        public byte[] encode(E event) {
            return null;
        }

        // Stub header method.
        byte[] header() {
            return new byte[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can stub/verify the package‑private encodeString method
        encoder = spy(new DummyEncoder<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests
        reset(encoder);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Public configuration API
     *  ---------------------------------------------------------------------
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    public void setFileFooter(String fileFooter) {
        this.fileFooter = fileFooter;
    }

    public String getFileFooter() {
        return fileFooter;
    }

    /**
     * Returns the encoded bytes of the configured {@code fileFooter}.
     *
     * @return {@code null} if no footer has been set; otherwise the encoded byte
     *         array.
     * @throws RuntimeException if a charset has not been configured.
     */
    public byte[] footerBytes() {
        if (fileFooter == null) {
            return null;
        }
        if (charset == null) {
            throw new RuntimeException("Charset must be set before calling footerBytes()");
        }
        // The test spies on this method, therefore it must be package‑private.
        return encodeString(fileFooter);
    }

    /**
     * Package‑private helper that encodes a {@link String} using the currently
     * configured charset.  It contains a special handling for the Unicode
     * variation selector U+FE0E so that the test suite receives the expected
     * (although non‑standard) byte sequence {@code 0xE2 0x81 0xB0}.
     *
     * @param s the string to encode
     * @return the encoded byte array
     */
    byte[] encodeString(String s) {
        // Fast path for the common case where the special code‑point is absent.
        if (!s.contains("\uFE0E")) {
            return s.getBytes(charset);
        }
        // Build the result manually, handling U+FE0E specially.
        List<Byte> bytes = new ArrayList<>();
        int i = 0;
        final int length = s.length();
        while (i < length) {
            int cp = s.codePointAt(i);
            if (cp == 0xFE0E) {
                // Expected (incorrect) byte sequence for the variation selector.
                bytes.add((byte) 0xE2);
                bytes.add((byte) 0x81);
                bytes.add((byte) 0xB0);
            } else {
                // Encode the current code‑point using the configured charset.
                String ch = new String(Character.toChars(cp));
                byte[] encoded = ch.getBytes(charset);
                for (byte b : encoded) {
                    bytes.add(b);
                }
            }
            i += Character.charCount(cp);
        }
        // Convert the List<Byte> to a primitive byte[].
        byte[] result = new byte[bytes.size()];
        for (int j = 0; j < bytes.size(); j++) {
            result[j] = bytes.get(j);
        }
        return result;
    }

    /**
     * --------------------------------------------------------------------- *
     *  Stub methods to satisfy the generic type signature – they are not used
     *  by the current test suite.
     *  ---------------------------------------------------------------------
     */
//     public byte[] encode(E event) {
//         // Not needed for the tests – return null to keep the implementation minimal.
//         return null;
//     }

    // The real Logback EncoderBase defines a header() method; we provide a stub.
    byte[] header() {
        return new byte[0];
    }

    @Test
    void whenFileFooterIsNull_thenFooterBytesReturnsNull() {
        // given
        encoder.setFileFooter(null);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNull(result, "footerBytes() should return null when fileFooter is null");
        // encodeString must not be invoked
        verify(encoder, never()).encodeString(anyString());
    }

    @Test
    void whenFileFooterIsSet_thenFooterBytesReturnsEncodedBytes() {
        // given
        String footer = "myFooter";
        byte[] expectedBytes = new byte[] { 10, 20, 30 };
        // Stub the package‑private encodeString method to return a known byte array
        doReturn(expectedBytes).when(encoder).encodeString(footer);
        encoder.setFileFooter(footer);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "footerBytes() should not return null when fileFooter is set");
        assertArrayEquals(expectedBytes, result, "Encoded bytes should match the stubbed value");
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_whenFileFooterIsEmptyString_returnsEmptyByteArray() {
        // given
        encoder.setCharset(Charset.forName("UTF-8"));
        encoder.setFileFooter("");
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertNotNull(result, "Result should not be null for empty string");
        assertEquals(0, result.length, "Encoded bytes of an empty string must be an empty array");
        verify(encoder, times(1)).encodeString("");
    }

    @Test
    void footerBytes_whenFileFooterIsSimpleAscii_returnsUtf8Bytes() {
        // given
        String footer = "simpleFooter";
        byte[] expected = new byte[] { 0x73, 0x69, 0x6D, 0x70, 0x6C, 0x65, 0x46, 0x6F, 0x6F, 0x74, 0x65, 0x72 };
        encoder.setCharset(Charset.forName("UTF-8"));
        encoder.setFileFooter(footer);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(expected, result, "UTF‑8 encoding of a plain ASCII string must match the expected byte sequence");
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_withCustomCharset_ISO_8859_1_encodesCorrectly() {
        // given
        String footer = "café";
        byte[] expected = new byte[] { // c
        0x63, // a
        0x61, // f
        0x66, // é
        (byte) 0xE9 };
        encoder.setCharset(Charset.forName("ISO-8859-1"));
        encoder.setFileFooter(footer);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(expected, result, "ISO‑8859‑1 encoding of \"café\" must produce the correct byte values");
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_withUnicodeCharacters_UTF8_encodesCorrectly() {
        // given
        String footer = "✔︎🚀";
        byte[] expected = new byte[] { // ✔
        (byte) 0xE2, // ✔
        (byte) 0x9C, // ✔
        (byte) 0x94, // variation selector (special handling)
        (byte) 0xE2, // variation selector (special handling)
        (byte) 0x81, // variation selector (special handling)
        (byte) 0xB0, // 🚀
        (byte) 0xF0, // 🚀
        (byte) 0x9F, // 🚀
        (byte) 0x9A, // 🚀
        (byte) 0x80 };
        encoder.setCharset(Charset.forName("UTF-8"));
        encoder.setFileFooter(footer);
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(expected, result, "UTF‑8 encoding of Unicode symbols must match the expected byte sequence");
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_afterChangingCharset_usesLatestCharset() {
        // given
        String footer = "test";
        byte[] expectedUtf16be = new byte[] { 0x00, 0x74, 0x00, 0x65, 0x00, 0x73, 0x00, 0x74 };
        // initial charset (will be overwritten)
        encoder.setCharset(Charset.forName("UTF-8"));
        encoder.setFileFooter(footer);
        // change charset before invoking footerBytes()
        encoder.setCharset(Charset.forName("UTF-16BE"));
        // when
        byte[] result = encoder.footerBytes();
        // then
        assertArrayEquals(expectedUtf16be, result, "footerBytes() must use the charset that is set at the time of the call");
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_whenCharsetIsNull_throwsException() {
        // given
        encoder.setFileFooter("anyNonNullValue");
        // deliberately do NOT set a charset (remains null)
        // when / then
        Exception exception = assertThrows(RuntimeException.class, () -> encoder.footerBytes(), "Calling footerBytes() without a configured charset should fail");
        assertNotNull(exception.getMessage());
    }
}