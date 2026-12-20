package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DatePatternToRegexUtilTest {

    /**
     * Helper that injects a mocked {@link CharSequenceToRegexMapper} into a
     * {@link DatePatternToRegexUtil} instance using reflection.
     */
    private DatePatternToRegexUtil createUtilWithMockMapper(String pattern,
                                                            CharSequenceToRegexMapper mockMapper) throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
        mapperField.setAccessible(true);
        mapperField.set(util, mockMapper);
        return util;
    }

    /**
     * Verifies that an empty pattern produces an empty regex and that the mapper
     * is never invoked.
     */
    @Test
    public void testEmptyPattern() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        DatePatternToRegexUtil util = createUtilWithMockMapper("", mockMapper);

        String result = util.toRegex();

        assertEquals("Empty pattern must yield empty regex", "", result);
        verifyNoInteractions(mockMapper);
    }

    /**
     * Single‑character pattern – only one token should be generated.
     */
    @Test
    public void testSingleCharacterPattern() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("T1");

        DatePatternToRegexUtil util = createUtilWithMockMapper("a", mockMapper);
        String result = util.toRegex();

        assertEquals("Single character pattern should yield one token", "T1", result);
        verify(mockMapper, times(1)).toRegex(any(CharSequenceState.class));
    }

    /**
     * Repeating characters are collapsed into a single token.
     */
    @Test
    public void testRepeatingCharactersCollapsed() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // Return a distinct token for each invocation (T1, T2, …)
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(new Answer<String>() {
            private int count = 0;
            @Override
            public String answer(InvocationOnMock invocation) {
                count++;
                return "T" + count;
            }
        });

        DatePatternToRegexUtil util = createUtilWithMockMapper("aaabbb", mockMapper);
        String result = util.toRegex();

        // Expected tokens: "a"*3 -> T1, "b"*3 -> T2   => "T1T2"
        assertEquals("Pattern \"aaabbb\" should yield two tokens", "T1T2", result);
        verify(mockMapper, times(2)).toRegex(any(CharSequenceState.class));
    }

    /**
     * Alternating characters should each form their own token.
     */
    @Test
    public void testAlternatingCharacters() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(new Answer<String>() {
            private int count = 0;
            @Override
            public String answer(InvocationOnMock invocation) {
                count++;
                return "T" + count;
            }
        });

        DatePatternToRegexUtil util = createUtilWithMockMapper("ababa", mockMapper);
        String result = util.toRegex();

        // Tokens: a,b,a,b,a => 5 tokens -> T1T2T3T4T5
        assertEquals("Alternating pattern should yield five tokens", "T1T2T3T4T5", result);
        verify(mockMapper, times(5)).toRegex(any(CharSequenceState.class));
    }

    /**
     * A realistic date‑pattern typical for logback configuration.
     * The test checks that the correct number of tokens is produced.
     */
    @Test
    public void testTypicalDatePattern() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(new Answer<String>() {
            private int count = 0;
            @Override
            public String answer(InvocationOnMock invocation) {
                count++;
                return "T" + count;
            }
        });

        // Pattern: yyyy-MM-dd HH:mm:ss
        String pattern = "yyyy-MM-dd HH:mm:ss";
        DatePatternToRegexUtil util = createUtilWithMockMapper(pattern, mockMapper);
        String result = util.toRegex();

        // Token breakdown:
        // 1) y*4
        // 2) '-'
        // 3) M*2
        // 4) '-'
        // 5) d*2
        // 6) ' '
        // 7) H*2
        // 8) ':'
        // 9) m*2
        //10) ':'
        //11) s*2
        // => 11 tokens
        String expected = "T1T2T3T4T5T6T7T8T9T10T11";
        assertEquals("Typical date pattern should yield 11 tokens", expected, result);
        verify(mockMapper, times(11)).toRegex(any(CharSequenceState.class));
    }

    /**
     * Pattern containing consecutive identical literals (e.g., two dashes) should
     * be collapsed into a single token because they are the same character.
     */
    @Test
    public void testConsecutiveIdenticalLiterals() throws Exception {
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(new Answer<String>() {
            private int count = 0;
            @Override
            public String answer(InvocationOnMock invocation) {
                count++;
                return "T" + count;
            }
        });

        // Pattern: "----" (four hyphens)
        DatePatternToRegexUtil util = createUtilWithMockMapper("----", mockMapper);
        String result = util.toRegex();

        // All hyphens collapse into a single token => one call
        assertEquals("Four consecutive hyphens should be a single token", "T1", result);
        verify(mockMapper, times(1)).toRegex(any(CharSequenceState.class));
    }
}
