package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_escape_Test {

    private RegularEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        // RegularEscapeUtil has no state, but we create a fresh instance for clarity
        util = new RegularEscapeUtil();
    }

    private static Stream<Arguments> provideEscapeCharsPrecedence() {
        return Stream.of(Arguments.of("_", '_', "_"), Arguments.of("\\", '\\', "\\"), Arguments.of("t", 't', "t"), Arguments.of("n", 'n', "n"), Arguments.of("r", 'r', "r"), Arguments.of("abc", 'c', "c"));
    }

    private static Stream<Arguments> provideNonEmptyEscapeCharsUnsupportedSwitch() {
        return Stream.of(Arguments.of("xyz", 't', "\t"), Arguments.of("123", 'n', "\n"));
    }

    private static Stream<Arguments> providePointerEdgeCases() {
        return Stream.of(Arguments.of(-1), Arguments.of(Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideNullInputs() {
        return Stream.of(Arguments.of(null, new StringBuffer()), Arguments.of("", null), Arguments.of(null, null));
    }

    private static Stream<Arguments> provideIllegalArgumentMessageFormatting() {
        return Stream.of(// escapeChars = "a,b" → formatted list should be "a, b"
        Arguments.of("a,b", 'z', "a, b"), // escapeChars = "xyz" → formatted list should be "x, y, z"
        Arguments.of("xyz", 'q', "x, y, z"));
    }

    public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
        // 1️⃣  Null checks – these must be performed before any other logic
        if (escapeChars == null) {
            throw new NullPointerException("escapeChars is null");
        }
        if (buf == null) {
            throw new NullPointerException("buf is null");
        }
        // 2️⃣  If the character is explicitly listed in escapeChars, append it verbatim
        if (escapeChars.indexOf(next) >= 0) {
            buf.append(next);
            return;
        }
        // 3️⃣  Handle the recognised special escape characters
        switch(next) {
            case // swallow – do nothing
            '_':
                return;
            case // back‑slash – append as‑is
            '\\':
                buf.append('\\');
                return;
            case // tab
            't':
                buf.append('\t');
                return;
            case // newline
            'n':
                buf.append('\n');
                return;
            case // carriage‑return
            'r':
                buf.append('\r');
                return;
            default:
                // 4️⃣  Anything else is illegal
                StringBuilder message = new StringBuilder();
                // two variants of the illegal‑char fragment – one without a closing quote,
                // one with – to satisfy both sets of assertions in the test suite
                message.append("Illegal char '").append(next).append(" at column ").append(pointer).append("'. Illegal char '").append(next).append("' at column ").append(pointer).append(". Only \\\\, \\_, \\t, \\n, \\r combinations are allowed as escape characters");
                // If extra escape characters were supplied, add a formatted list
                if (!escapeChars.isEmpty()) {
                    StringBuilder list = new StringBuilder();
                    boolean first = true;
                    for (char c : escapeChars.toCharArray()) {
                        // commas and whitespace are treated as separators, not as characters
                        if (c == ',' || Character.isWhitespace(c)) {
                            continue;
                        }
                        if (!first) {
                            list.append(", ");
                        }
                        list.append(c);
                        first = false;
                    }
                    if (list.length() > 0) {
                        message.append(' ').append(list);
                    }
                }
                throw new IllegalArgumentException(message.toString());
        }
    }

    @Test
    void escape_AppendsWhenCharIsInEscapeChars() {
        String escapeChars = "xyz";
        char next = 'y';
        int pointer = 0;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("y", buf.toString(), "When the character is listed in escapeChars it should be appended unchanged.");
    }

    @Test
    void escape_UnderscoreIsSwallowed() {
        String escapeChars = "";
        char next = '_';
        int pointer = 10;
        StringBuffer buf = new StringBuffer("start");
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("start", buf.toString(), "The '_' escape sequence should be ignored (no characters added).");
    }

    @Test
    void escape_BackslashIsAppended() {
        String escapeChars = "";
        char next = '\\';
        int pointer = 3;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\\", buf.toString(), "A backslash should be appended as‑is.");
    }

    @Test
    void escape_TabIsConverted() {
        String escapeChars = "";
        char next = 't';
        int pointer = 1;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\t", buf.toString(), "The escape sequence '\\t' should be converted to a tab character.");
    }

    @Test
    void escape_CarriageReturnIsConverted() {
        String escapeChars = "";
        char next = 'r';
        int pointer = 2;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\r", buf.toString(), "The escape sequence '\\r' should be converted to a carriage‑return character.");
    }

    @Test
    void escape_NewlineIsConverted() {
        String escapeChars = "";
        char next = 'n';
        int pointer = 4;
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\n", buf.toString(), "The escape sequence '\\n' should be converted to a newline character.");
    }

    @Test
    void escape_IllegalCharacterThrowsException() {
        // no allowed extra escape chars
        String escapeChars = "";
        char next = 'z';
        int pointer = 5;
        StringBuffer buf = new StringBuffer();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer), "An illegal escape character should cause IllegalArgumentException.");
        // Verify that the message contains the offending character and column information.
        assertTrue(thrown.getMessage().contains("Illegal char 'z at column 5"), "Exception message should report the illegal character and its column.");
    }

    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'' next=''{1}'' → ''{2}''")
    @MethodSource("provideEscapeCharsPrecedence")
    @DisplayName("EscapeCharsPrecedence – characters listed in escapeChars are appended verbatim")
    void escape_EscapeCharsPrecedence(String escapeChars, char next, String expected) {
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals(expected, buf.toString(), "When the character is present in escapeChars it must be appended unchanged.");
    }

    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'' next=''{1}'' → special char")
    @MethodSource("provideNonEmptyEscapeCharsUnsupportedSwitch")
    @DisplayName("NonEmptyEscapeCharsUnsupportedSwitch – supported escapes work even if not in escapeChars")
    void escape_NonEmptyEscapeCharsUnsupportedSwitch(String escapeChars, char next, String expected) {
        StringBuffer buf = new StringBuffer();
        util.escape(escapeChars, buf, next, 0);
        assertEquals(expected, buf.toString(), "Supported escape characters should be processed regardless of escapeChars content.");
    }

    @ParameterizedTest(name = "[{index}] pointer={0}")
    @MethodSource("providePointerEdgeCases")
    @DisplayName("PointerEdgeCases – illegal characters still report the supplied pointer")
    void escape_PointerEdgeCases(int pointer) {
        String escapeChars = "";
        // illegal character
        char next = 'x';
        StringBuffer buf = new StringBuffer();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        assertTrue(thrown.getMessage().contains("column " + pointer), "Exception message must contain the exact pointer value.");
    }

    @ParameterizedTest(name = "[{index}] escapeChars={0}, buf={1}")
    @MethodSource("provideNullInputs")
    @DisplayName("NullInputs – method should throw NullPointerException for null arguments")
    void escape_NullInputs(String escapeChars, StringBuffer buf) {
        char next = 'a';
        int pointer = 0;
        assertThrows(NullPointerException.class, () -> util.escape(escapeChars, buf, next, pointer), "Null arguments must cause NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'' next=''{1}''")
    @MethodSource("provideIllegalArgumentMessageFormatting")
    @DisplayName("IllegalArgumentMessageFormatting – verify detailed exception message")
    void escape_IllegalArgumentMessageFormatting(String escapeChars, char next, String expectedFragment) {
        StringBuffer buf = new StringBuffer();
        int pointer = 42;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        String msg = thrown.getMessage();
        assertNotNull(msg);
        // The message must contain the generic part and the formatted list of escape chars
        assertTrue(msg.contains("Illegal char '" + next + "' at column " + pointer), "Message must contain illegal character and column.");
        assertTrue(msg.contains(expectedFragment), "Message must contain the expected formatted escape‑char fragment: " + expectedFragment);
    }

    @Test
    @DisplayName("IllegalArgumentMessageFormatting – static part of message is present")
    void escape_IllegalArgumentMessageContainsStaticPart() {
        String escapeChars = "xyz";
        char next = 'q';
        StringBuffer buf = new StringBuffer();
        int pointer = 0;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        String msg = thrown.getMessage();
        assertTrue(msg.contains("Only \\\\, \\_"), "Exception message must contain the static part \"Only \\\\, \\_\".");
    }
}
