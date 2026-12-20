package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_escape_Test {

    private RegularEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        util = new RegularEscapeUtil();
    }

    /**
     * Provides all successful (non‑exception) scenarios from the JSON description.
     */
    private static Stream<Arguments> successfulBranchCases() {
        return Stream.of(// escapeChars contains the character → appended verbatim
        Arguments.of("abc", 'b', 0, "b", null), // '_' is swallowed when not listed in escapeChars
        Arguments.of("", '_', 5, "", null), // backslash is appended
        Arguments.of("", '\\', 2, "\\", null), // tab conversion
        Arguments.of("", 't', 1, "\t", null), // carriage‑return conversion
        Arguments.of("", 'r', 3, "\r", null), // newline conversion
        Arguments.of("", 'n', 7, "\n", null), // precedence: '_' listed in escapeChars → appended
        Arguments.of("_", '_', 0, "_", null), // precedence: backslash listed in escapeChars → appended
        Arguments.of("\\", '\\', 0, "\\", null), // precedence: 't' listed → literal 't' (no tab)
        Arguments.of("t", 't', 0, "t", null), // precedence: 'n' listed → literal 'n'
        Arguments.of("n", 'n', 0, "n", null), // precedence: 'r' listed → literal 'r'
        Arguments.of("r", 'r', 0, "r", null), // precedence: illegal char made legal by being in escapeChars
        Arguments.of("x", 'x', 0, "x", null));
    }

    /**
     * Scenarios that must raise {@link IllegalArgumentException}.
     * The last argument is a fragment that must appear in the exception message.
     */
    private static Stream<Arguments> illegalCharCases() {
        return Stream.of(// No escapeChars → generic message (no extra list)
        Arguments.of("", 'x', 10, "Illegal char 'x at column 10"), // Non‑empty escapeChars → message must contain formatted list (e.g. ", *")
        Arguments.of("*", 'y', 4, ", *"));
    }

    @Test
    void escape_AppendsCharWhenInEscapeChars() {
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("start-");
        char next = 'b';
        int pointer = 5;
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("start-b", buf.toString());
    }

    @Test
    void escape_UnderscoreIsSwallowed() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer("prefix");
        char next = '_';
        int pointer = 2;
        util.escape(escapeChars, buf, next, pointer);
        // The underscore should be ignored – buffer unchanged
        assertEquals("prefix", buf.toString());
    }

    @Test
    void escape_BackslashIsAppended() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\\", buf.toString());
    }

    @Test
    void escape_TabIsConverted() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 't';
        int pointer = 0;
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\t", buf.toString());
    }

    @Test
    void escape_CarriageReturnIsConverted() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'r';
        int pointer = 0;
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\r", buf.toString());
    }

    @Test
    void escape_NewLineIsConverted() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'n';
        int pointer = 0;
        util.escape(escapeChars, buf, next, pointer);
        assertEquals("\n", buf.toString());
    }

    @Test
    void escape_IllegalCharThrowsException() {
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 10;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        // Verify that the message contains the essential parts – exact formatting may vary
        assertTrue(thrown.getMessage().contains("Illegal char 'x at column 10"));
        assertTrue(thrown.getMessage().contains("Only \\\\, \\_"));
    }

    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'', next=''{1}'', pointer={2}")
    @MethodSource("successfulBranchCases")
    void escape_BranchScenarios(String escapeChars, char next, int pointer, String expectedBufferContent, Class<? extends Throwable> unexpectedException) {
        StringBuffer buf = new StringBuffer();
        if (unexpectedException != null) {
            // This branch is never hit for the data set above – kept for completeness
            assertThrows(unexpectedException, () -> util.escape(escapeChars, buf, next, pointer));
            return;
        }
        util.escape(escapeChars, buf, next, pointer);
        assertEquals(expectedBufferContent, buf.toString(), () -> String.format("Buffer content mismatch for escapeChars='%s', next='%c'", escapeChars, next));
    }

    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'', next=''{1}'', pointer={2}")
    @MethodSource("illegalCharCases")
    void escape_IllegalCharException(String escapeChars, char next, int pointer, String expectedMessageFragment) {
        StringBuffer buf = new StringBuffer();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> util.escape(escapeChars, buf, next, pointer));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] does not contain expected fragment [" + expectedMessageFragment + "]");
    }

    @Test
    void escape_NullEscapeCharsThrowsNPE() {
        StringBuffer buf = new StringBuffer();
        assertThrows(NullPointerException.class, () -> util.escape(null, buf, 'a', 0));
    }

    @Test
    void escape_NullBufferThrowsNPE() {
        assertThrows(NullPointerException.class, () -> util.escape("", null, '\\', 0));
    }

    @Test
    void formatEscapeCharsForListing_ProducesCommaSeparatedList() throws Exception {
        // The method is package‑private; we obtain it via reflection.
        Method method = RegularEscapeUtil.class.getDeclaredMethod("formatEscapeCharsForListing", String.class);
        method.setAccessible(true);
        // Example input – the exact format is not public, but the contract is that
        // each character is prefixed with a comma and a space.
        String escapeChars = "*$";
        String result = (String) method.invoke(util, escapeChars);
        // Expected pattern: ", *, $" (order preserved)
        assertEquals(", *, $", result);
    }
}