package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class) // kept from the template; no mocks are actually used
class RestrictedEscapeUtil_escape_Test{

    /** Instance of the class under test. */
    private RestrictedEscapeUtil escapeUtil;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        escapeUtil = new RestrictedEscapeUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /**
     * When the character to be escaped is present in the {@code escapeChars}
     * string, the method should simply append that character to the buffer.
     */
    @Test
    void escape_whenCharIsInEscapeChars_appendsCharOnly() {
        // given
        String escapeChars = "%)";               // two characters that are allowed to be escaped
        StringBuffer buf = new StringBuffer("prefix");
        char next = '%';                         // this char is in escapeChars
        int pointer = 0;                         // not used by the implementation

        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);

        // then
        // The buffer should contain the original prefix plus the escaped character only.
        assertEquals("prefix%", buf.toString(),
                "The character present in escapeChars should be appended without a preceding backslash.");
    }

    /**
     * When the character to be escaped is *not* present in the {@code escapeChars}
     * string, the method should prepend a backslash before the character.
     */
    @Test
    void escape_whenCharIsNotInEscapeChars_appendsBackslashAndChar() {
        // given
        String escapeChars = "%)";               // same set as before
        StringBuffer buf = new StringBuffer("data");
        char next = 'a';                         // not in escapeChars
        int pointer = 42;                        // arbitrary value, not used

        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);

        // then
        // The buffer should contain the original data plus a backslash and the character.
        assertEquals("data\\a", buf.toString(),
                "A character not listed in escapeChars should be escaped with a leading backslash.");
    }

    /**
     * Edge case: an empty {@code escapeChars} string means *every* character
     * must be escaped with a backslash.
     */
    @Test
    void escape_withEmptyEscapeChars_escapesEveryChar() {
        // given
        String escapeChars = "";                 // nothing is allowed unescaped
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 1;

        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);

        // then
        assertEquals("\\x", buf.toString(),
                "With an empty escapeChars string, any character should be escaped with a backslash.");
    }

    /**
     * Edge case: {@code escapeChars} contains the backslash itself.
     * The implementation treats it like any other character – it will be appended
     * without an additional backslash.
     */
    @Test
    void escape_whenEscapeCharsContainsBackslash_appendsBackslashOnly() {
        // given
        String escapeChars = "\\";               // backslash is considered an escape char
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 0;

        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);

        // then
        assertEquals("\\", buf.toString(),
                "If backslash is listed in escapeChars, it should be appended directly.");
    }
}