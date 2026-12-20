package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class DatePatternToRegexUtilTest {

    /**
     * Helper method to invoke the private {@code tokenize} method via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        java.lang.reflect.Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Helper method to read a private final field via reflection.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Verify that the constructor correctly stores the pattern and its length.
     */
    @Test
    public void testConstructorInitialisation() throws Exception {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        // Check the stored pattern
        assertEquals("Stored pattern should match the constructor argument",
                pattern, getPrivateField(util, "datePattern"));

        // Check the stored length
        assertEquals("Stored length should be pattern.length()",
                pattern.length(), getPrivateField(util, "datePatternLength"));
    }

    /**
     * Tokenize a pattern where each character is different.
     * Expected: one CharSequenceState per character, each with occurrence = 1.
     */
    @Test
    public void testTokenizeAllDifferentChars() throws Exception {
        String pattern = "abcde";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> seqList = invokeTokenize(util);

        assertEquals("There should be as many tokens as characters", pattern.length(), seqList.size());

        for (int i = 0; i < pattern.length(); i++) {
            CharSequenceState state = seqList.get(i);
            // Verify the character stored inside CharSequenceState via reflection
            char storedChar = (char) getPrivateField(state, "c");
            assertEquals("Token character should match pattern character", pattern.charAt(i), storedChar);
            int occurrences = (int) getPrivateField(state, "occurrences");
            assertEquals("Each token should have exactly one occurrence", 1, occurrences);
        }
    }

    /**
     * Tokenize a pattern with repeated characters.
     * Example pattern: "yyyy-MM-dd"
     * Expected token list:
     *   'y' x4, '-' x1, 'M' x2, '-' x1, 'd' x2
     */
    @Test
    public void testTokenizeWithRepeats() throws Exception {
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        List<CharSequenceState> seqList = invokeTokenize(util);

        // Expected breakdown
        char[] expectedChars = {'y', '-', 'M', '-', 'd'};
        int[] expectedCounts = {4, 1, 2, 1, 2};

        assertEquals("Token count should match expected", expectedChars.length, seqList.size());

        for (int i = 0; i < expectedChars.length; i++) {
            CharSequenceState state = seqList.get(i);
            char storedChar = (char) getPrivateField(state, "c");
            int occurrences = (int) getPrivateField(state, "occurrences");
            assertEquals("Char at token " + i + " mismatch", expectedChars[i], storedChar);
            assertEquals("Occurrences at token " + i + " mismatch", expectedCounts[i], occurrences);
        }
    }

    /**
     * Tokenize an empty pattern.
     * Expected: empty token list.
     */
    @Test
    public void testTokenizeEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> seqList = invokeTokenize(util);
        assertTrue("Token list should be empty for empty pattern", seqList.isEmpty());
    }

    /**
     * Verify that {@code toRegex()} returns an empty string when the pattern is empty.
     * This does not depend on the behaviour of {@link CharSequenceToRegexMapper}.
     */
    @Test
    public void testToRegexEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertEquals("Regex for empty pattern should be empty string", "", regex);
    }

    /**
     * Verify that {@code toRegex()} does not throw an exception for a simple pattern
     * when the underlying {@link CharSequenceToRegexMapper} is the default implementation.
     * Since we cannot control the mapper's behaviour (no public API), we only assert
     * that a non‑null string is returned.
     */
    @Test
    public void testToRegexSimplePatternDoesNotThrow() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy");
        String regex = util.toRegex();
        assertNotNull("Regex result should not be null for a simple pattern", regex);
    }
}
