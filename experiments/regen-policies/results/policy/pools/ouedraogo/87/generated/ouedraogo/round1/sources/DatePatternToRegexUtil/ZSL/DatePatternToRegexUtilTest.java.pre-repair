package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class DatePatternToRegexUtilTest {

    // Helper to replace the final `regexMapper` field with a mock
    private void injectMockMapper(DatePatternToRegexUtil util, CharSequenceToRegexMapper mockMapper) throws Exception {
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
        mapperField.setAccessible(true);
        // Remove final modifier if present (works on most JVMs for test purposes)
        java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(mapperField, mapperField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        mapperField.set(util, mockMapper);
    }

    // Helper to invoke the private `tokenize` method
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    @Test
    public void testConstructorInitializesFieldsCorrectly() throws Exception {
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        // Verify datePattern field
        Field patternField = DatePatternToRegexUtil.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        assertEquals("datePattern field should match constructor argument", pattern,
                patternField.get(util));

        // Verify datePatternLength field
        Field lengthField = DatePatternToRegexUtil.class.getDeclaredField("datePatternLength");
        lengthField.setAccessible(true);
        assertEquals("datePatternLength should equal pattern length", pattern.length(),
                lengthField.getInt(util));
    }

    @Test
    public void testTokenizeProducesCorrectNumberOfSequences() throws Exception {
        // Pattern: yyyy-MM-dd => sequences: yyyy, -, MM, -, dd  => 5 sequences
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        List<CharSequenceState> seqList = invokeTokenize(util);
        assertNotNull(seqList);
        assertEquals(5, seqList.size());

        // Pattern: abcdef => each character different => 6 sequences
        util = new DatePatternToRegexUtil("abcdef");
        seqList = invokeTokenize(util);
        assertEquals(6, seqList.size());

        // Pattern: "" (empty) => 0 sequences
        util = new DatePatternToRegexUtil("");
        seqList = invokeTokenize(util);
        assertTrue(seqList.isEmpty());

        // Pattern: "aaaaa" => single repeated character => 1 sequence
        util = new DatePatternToRegexUtil("aaaaa");
        seqList = invokeTokenize(util);
        assertEquals(1, seqList.size());
    }

    @Test
    public void testToRegexWithMockedMapperSimplePattern() throws Exception {
        // Pattern with 5 token sequences as explained above
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        // Create a mock CharSequenceToRegexMapper that returns a distinct token per call
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // For simplicity, always return "X"
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("X");

        // Inject the mock into the util instance
        injectMockMapper(util, mockMapper);

        // Call toRegex and verify result
        String regex = util.toRegex();
        assertEquals("Expected 5 concatenated tokens (one per sequence)", "XXXXX", regex);

        // Verify that mapper.toRegex was called exactly 5 times
        verify(mockMapper, times(5)).toRegex(any(CharSequenceState.class));
    }

    @Test
    public void testToRegexWithMockedMapperComplexPattern() throws Exception {
        // Pattern: "aaBBccDD" -> token sequences: aa, BB, cc, DD => 4 sequences
        String pattern = "aaBBccDD";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);

        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // Return different strings based on the character (we cannot read the char directly,
        // so we use the invocation order to simulate different returns)
        when(mockMapper.toRegex(any(CharSequenceState.class)))
                .thenReturn("A")   // first sequence
                .thenReturn("B")   // second
                .thenReturn("C")   // third
                .thenReturn("D");  // fourth

        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertEquals("ABCD", regex);
        verify(mockMapper, times(4)).toRegex(any(CharSequenceState.class));
    }

    @Test
    public void testToRegexWithEmptyPatternReturnsEmptyString() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");

        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // No calls expected, but provide a default stub to avoid NPE if called
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("Z");

        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertEquals("", regex);
        // Ensure mapper was never invoked
        verify(mockMapper, never()).toRegex(any(CharSequenceState.class));
    }

    @Test
    public void testTokenizeHandlesSingleCharacterPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("x");
        List<CharSequenceState> seqList = invokeTokenize(util);
        assertEquals(1, seqList.size());
        // Verify that the single CharSequenceState instance is of the correct class
        assertTrue(seqList.get(0) instanceof CharSequenceState);
    }
}
