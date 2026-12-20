package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_toString_Test {

    @Mock
    PrintStream // mock for the target PrintStream
    mockPrintStream;

    // instance under test
    TeeOutputStream teeOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh TeeOutputStream for each test, injecting the mocked PrintStream.
        teeOutputStream = new TeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        teeOutputStream = null;
    }

    /**
     * Helper that writes a whole {@code String} to the TeeOutputStream using the
     * {@code write(int)} method (one byte per character). This works for ASCII
     * characters because their code point fits into a single byte.
     */
    private static void writeString(TeeOutputStream tos, String s) throws IOException {
        for (char c : s.toCharArray()) {
            tos.write((int) c);
        }
    }

    /**
     * Test groups that can be expressed as “write a string, then call toString()”.
     * The data provider supplies the string to write and the expected result.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> stringWriteProvider() {
        return Stream.of(// Empty ByteArrayOutputStream
        org.junit.jupiter.params.provider.Arguments.of("", ""), // SingleByteWrite – ASCII 'A'
        org.junit.jupiter.params.provider.Arguments.of("A", "A"), // MultipleByteWrite – classic sentence
        org.junit.jupiter.params.provider.Arguments.of("Hello, World!", "Hello, World!"), // LargeDataWrite – 50 'x' characters
        org.junit.jupiter.params.provider.Arguments.of("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"));
    }

    @Test
    void toString_returnsAllWrittenData() throws IOException {
        // GIVEN
        String expected = "Hello, TeeOutputStream!";
        // WHEN – write each character as a byte using the write(int) API.
        for (char c : expected.toCharArray()) {
            teeOutputStream.write((int) c);
        }
        // THEN – the internal ByteArrayOutputStream should contain the same data,
        // and toString() must return it.
        assertEquals(expected, teeOutputStream.toString(), "toString() should return the concatenated characters that were written");
    }

    @Test
    void toString_returnsEmptyStringWhenNothingWritten() {
        // GIVEN – no write operations performed.
        // THEN
        assertEquals("", teeOutputStream.toString(), "toString() should return an empty string when no data has been written");
    }

    @ParameterizedTest(name = "[{index}] write \"{0}\" → toString() == \"{1}\"")
    @MethodSource("stringWriteProvider")
    void toString_writesVariousStrings(String input, String expected) throws IOException {
        // GIVEN – the input string is written byte‑by‑byte.
        writeString(teeOutputStream, input);
        // WHEN
        String actual = teeOutputStream.toString();
        // THEN
        assertEquals(expected, actual, () -> "Expected toString() to return the exact string that was written");
    }

    /**
     * UnicodeByteWrite_UTF8 – write raw UTF‑8 bytes for the character 'é' (0xC3 0xA9).
     */
    @Test
    void toString_handlesUtf8UnicodeByteSequence() throws IOException {
        // GIVEN – write the two UTF‑8 bytes that encode 'é'
        teeOutputStream.write(0xC3);
        teeOutputStream.write(0xA9);
        // WHEN
        String actual = teeOutputStream.toString();
        // THEN – on a UTF‑8 default platform charset the result must be "é"
        assertEquals("é", actual, "toString() should decode the UTF‑8 byte sequence 0xC3 0xA9 as the character 'é'");
    }

    /**
     * RepeatedToStringCalls – ensure that multiple calls to toString() do not
     * modify the underlying buffer.
     */
    @Test
    void toString_isIdempotentAcrossRepeatedCalls() throws IOException {
        // GIVEN
        String payload = "repeat";
        writeString(teeOutputStream, payload);
        // WHEN & THEN – call toString() three times, each must return the same value
        for (int i = 0; i < 3; i++) {
            assertEquals(payload, teeOutputStream.toString(), "Repeated toString() call #" + (i + 1) + " should return unchanged data");
        }
    }

    /**
     * WriteAfterToString – verify that the buffer reflects writes performed after
     * an earlier toString() call.
     */
    @Test
    void toString_reflectsWritesAfterPreviousCall() throws IOException {
        // FIRST PART – write "first" and verify
        writeString(teeOutputStream, "first");
        assertEquals("first", teeOutputStream.toString(), "First toString() call should return \"first\"");
        // SECOND PART – write "second" and verify concatenated result
        writeString(teeOutputStream, "second");
        assertEquals("firstsecond", teeOutputStream.toString(), "Second toString() call should reflect the additional data");
    }
}
