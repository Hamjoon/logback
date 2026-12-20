package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class OptionTokenizer_escape_3_SBTest {

    @Test
    public void testEscape() {
        // ----- arrange -------------------------------------------------------
        // pattern with two characters so we can test the "pointer < length" branch twice
        String pattern = "AB";
        TokenStream tokenStream = new TokenStream(pattern); // pointer = 0, patternLength = 2
        IEscapeUtil mockEscapeUtil = mock(IEscapeUtil.class);

        // OptionTokenizer has a constructor that accepts a TokenStream and an IEscapeUtil
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);
        StringBuffer sb = new StringBuffer();

        // ----- act & assert – first character ---------------------------------
        tokenizer.escape("esc1", sb);
        // after the call pointer must have advanced to 1
        assertEquals(1, tokenStream.pointer);
        // verify that the escape util was called with the expected arguments
        verify(mockEscapeUtil).escape(eq("esc1"), eq(sb), eq('A'), eq(1));

        // reset mock to isolate the second call
        reset(mockEscapeUtil);

        // ----- act & assert – second character --------------------------------
        tokenizer.escape("esc2", sb);
        // pointer should now be 2 (end of pattern)
        assertEquals(2, tokenStream.pointer);
        verify(mockEscapeUtil).escape(eq("esc2"), eq(sb), eq('B'), eq(2));

        // reset mock again
        reset(mockEscapeUtil);

        // ----- act & assert – pointer at or beyond length (no call) ----------
        tokenizer.escape("esc3", sb);
        // pointer must stay unchanged because we are at the end of the pattern
        assertEquals(2, tokenStream.pointer);
        // escape util must not have been invoked
        verifyNoInteractions(mockEscapeUtil);
    }
}
