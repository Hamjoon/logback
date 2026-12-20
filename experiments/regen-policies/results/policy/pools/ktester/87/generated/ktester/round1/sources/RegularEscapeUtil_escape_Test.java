package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_escape_Test {

    private RegularEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        util = new RegularEscapeUtil();
    }

    /**
     * Provides arguments for {@link #escape_NullEscapeChars_ThrowsNPE}.
     */
    private static Stream<Arguments> nullEscapeCharsProvider() {
        return Stream.of(Arguments.of(null, new StringBuffer(), 'a', 5));
    }

    /**
     * Provides arguments for {@link #escape_NullBuffer_ThrowsNPE}.
     */
    private static Stream<Arguments> nullBufferProvider() {
        return Stream.of(Arguments.of("", null, 'a', 0));
    }

    /**
     * Provides arguments for {@link #escape_IllegalCharacter_ThrowsException}.
     */
    private static Stream<Arguments> illegalCharProvider() {
        return Stream.of(// Case 1: empty escapeChars, unsupported character 'x', positive pointer
        Arguments.of("", new StringBuffer(), 'x', 10, "Illegal char 'x", "at column 10"), // Case 2: non‑empty escapeChars, unsupported character 'z', negative pointer
        Arguments.of("abc", new StringBuffer(), 'z', -1, "Illegal char 'z", "at column -1"));
    }

    @Test
    void escape_AppendsWhenCharIsInEscapeChars() {
        String escapeChars = "xyz";
        char next = 'y';
        StringBuffer buf = new StringBuffer("prefix-");
        util.escape(escapeChars, buf, next, 5);
        assertEquals("prefix-y", buf.toString(), "When the character is listed in escapeChars it should be appended unchanged.");
    }

    @Test
    void escape_UnderscoreIsSwallowed() {
        String escapeChars = "";
        char next = '_';
        StringBuffer buf = new StringBuffer("start");
        util.escape(escapeChars, buf, next, 3);
        assertEquals("start", buf.toString(), "The '_' escape sequence should be ignored (swallowed).");
    }

    @Test
    void escape_BackslashIsAppended() {
        String escapeChars = "";
        char next = '\\';
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\\", buf.toString(), "A backslash should be appended as‑is.");
    }

    @Test
    void escape_TabIsConverted() {
        String escapeChars = "";
        char next = 't';
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\t", buf.toString(), "The escape sequence '\\t' should be converted to a tab character.");
    }

    @Test
    void escape_CarriageReturnIsConverted() {
        String escapeChars = "";
        char next = 'r';
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\r", buf.toString(), "The escape sequence '\\r' should be converted to a carriage‑return character.");
    }

    @Test
    void escape_NewlineIsConverted() {
        String escapeChars = "";
        char next = 'n';
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals("\n", buf.toString(), "The escape sequence '\\n' should be converted to a newline character.");
    }

    @Test
    void escape_IllegalCharacterThrowsException() {
        String escapeChars = "ab";
        char next = 'z';
        StringBuffer buf = new StringBuffer();
        int pointer = 7;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        // Verify that the message contains the illegal character and the column information.
        String msg = ex.getMessage();
        assertTrue(msg.contains("Illegal char 'z"), "Exception message should mention the illegal character.");
        assertTrue(msg.contains("at column 7"), "Exception message should mention the column index.");
        // The message should also hint at the allowed escape characters.
        assertTrue(msg.contains("Only \\\\, \\_"), "Exception message should list the basic allowed escapes.");
    }

    @ParameterizedTest(name = "[{index}] escape(null, buf, ''{2}'', {3}) → NPE")
    @MethodSource("nullEscapeCharsProvider")
    void escape_NullEscapeChars_ThrowsNPE(String escapeChars, StringBuffer buf, char next, int pointer) {
        // When escapeChars is null the method should throw NullPointerException
        assertThrows(NullPointerException.class, () -> util.escape(escapeChars, buf, next, pointer), "Calling escape with a null escapeChars should result in NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] escape(\"{0}\", null, ''{2}'', {3}) → NPE")
    @MethodSource("nullBufferProvider")
    void escape_NullBuffer_ThrowsNPE(String escapeChars, StringBuffer buf, char next, int pointer) {
        // When buf is null any attempt to append should raise NullPointerException
        assertThrows(NullPointerException.class, () -> util.escape(escapeChars, buf, next, pointer), "Calling escape with a null buffer should result in NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] escape(\"{0}\", buf, ''{2}'', {3}) → IllegalArgumentException")
    @MethodSource("illegalCharProvider")
    void escape_IllegalCharacter_ThrowsException(String escapeChars, StringBuffer buf, char next, int pointer, String expectedCharSnippet, String expectedPointerSnippet) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer), "Unsupported character should cause IllegalArgumentException.");
        String msg = ex.getMessage();
        // Verify that the message mentions the illegal character and the column index.
        assertTrue(msg.contains(expectedCharSnippet), "Exception message should contain the illegal character description.");
        assertTrue(msg.contains(expectedPointerSnippet), "Exception message should contain the column information.");
        // Also ensure the generic part of the message is present.
        assertTrue(msg.contains("Only \\\\, \\_"), "Exception message should list the basic allowed escape characters.");
    }
}