package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DatePatternToRegexUtilTest {

    // -------------------------------------------------------------------------
    // Helper to replace the final `regexMapper` field with a Mockito mock.
    // -------------------------------------------------------------------------
    private void injectMockMapper(DatePatternToRegexUtil util, CharSequenceToRegexMapper mockMapper) throws Exception {
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
        mapperField.setAccessible(true);
        mapperField.set(util, mockMapper);
    }

    // -------------------------------------------------------------------------
    // 1. Constructor edge‑case: null pattern should throw NPE
    // -------------------------------------------------------------------------
    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void constructorShouldThrowNPEWhenPatternIsNull() {
        thrown.expect(NullPointerException.class);
        new DatePatternToRegexUtil(null);
    }

    // -------------------------------------------------------------------------
    // 2. Basic functionality – empty pattern yields empty regex
    // -------------------------------------------------------------------------
    @Test
    public void toRegexShouldReturnEmptyStringForEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        // inject a dummy mapper (it will never be called because there are no tokens)
        CharSequenceToRegexMapper dummyMapper = mock(CharSequenceToRegexMapper.class);
        injectMockMapper(util, dummyMapper);

        String regex = util.toRegex();
        assertThat(regex, is(""));
        // verify that the mapper was never invoked
        verifyNoInteractions(dummyMapper);
    }

    // -------------------------------------------------------------------------
    // 3. Single‑character pattern – one token → one mapper call
    // -------------------------------------------------------------------------
    @Test
    public void toRegexShouldReturnSingleMapperResultForSingleCharPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("x");
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // assume the mapper returns the literal string "X"
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("X");
        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertThat(regex, is("X"));
        // exactly one invocation
        verify(mockMapper, times(1)).toRegex(any(CharSequenceState.class));
    }

    // -------------------------------------------------------------------------
    // 4. Repeated characters – groups are collapsed
    // -------------------------------------------------------------------------
    @Test
    public void toRegexShouldCollapseRepeatedCharactersIntoOneMapperCallPerGroup() throws Exception {
        // pattern "yyyyMM" → two groups: 'y' (4 times) and 'M' (2 times)
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyyMM");
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // each group will be mapped to a distinct placeholder
        when(mockMapper.toRegex(argThat(state -> state.c == 'y'))).thenReturn("Y_GROUP");
        when(mockMapper.toRegex(argThat(state -> state.c == 'M'))).thenReturn("M_GROUP");
        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertThat(regex, is("Y_GROUPM_GROUP"));
        // verify exactly two calls – one per distinct group
        verify(mockMapper, times(1)).toRegex(argThat(state -> state.c == 'y'));
        verify(mockMapper, times(1)).toRegex(argThat(state -> state.c == 'M'));
    }

    // -------------------------------------------------------------------------
    // 5. Alternating characters – each character forms its own group
    // -------------------------------------------------------------------------
    @Test
    public void toRegexShouldCreateSeparateGroupForEachAlternatingCharacter() throws Exception {
        // pattern "ababa" → five groups (a,b,a,b,a)
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("ababa");
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // make the mapper return the character itself wrapped in brackets for visibility
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(invocation -> {
            CharSequenceState state = (CharSequenceState) invocation.getArgument(0);
            return "[" + state.c + "]";
        });
        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertThat(regex, is("[a][b][a][b][a]"));
        // five invocations expected
        verify(mockMapper, times(5)).toRegex(any(CharSequenceState.class));
    }

    // -------------------------------------------------------------------------
    // 6. Verify that tokenization correctly counts occurrences (indirectly)
    // -------------------------------------------------------------------------
    @Test
    public void internalTokenizationCountsOccurrencesCorrectly() throws Exception {
        // We cannot call `tokenize()` directly because it is private,
        // but we can infer the grouping by the number of mapper calls.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("hhhhmmss");
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // Return a fixed string for any group
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("*");
        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        // pattern has three groups: h(4), m(2), s(2) → expected three "*" concatenated
        assertThat(regex, is("***"));
        // verify three calls – one per distinct consecutive character run
        verify(mockMapper, times(3)).toRegex(any(CharSequenceState.class));
    }
}
