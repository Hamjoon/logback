package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionTokenizer_escape_3_SBTest {

    @Test
    public void testEscape() {
        // Arrange
        IEscapeUtil mockEscapeUtil = Mockito.mock(IEscapeUtil.class);
        String pattern = "abc";

        // OptionTokenizer expects a TokenStream, not a raw pattern string.
        OptionTokenizer.TokenStream tokenStream = new OptionTokenizer.TokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);

        // point to the first character
        tokenizer.tokenStream.pointer = 0;

        StringBuffer buf = new StringBuffer();

        // ---- First call -------------------------------------------------
        // pointer < patternLength, should invoke escapeUtil.escape
        tokenizer.escape("!", buf);

        // After first call pointer should be 1
        assertEquals(1, tokenizer.tokenStream.pointer);
        // The buffer is unchanged because the mock does not modify it
        assertEquals(0, buf.length());

        // Verify the exact interaction for the first character ('a' at index 0)
        verify(mockEscapeUtil).escape(eq("!"), eq(buf), eq('a'), eq(0));

        // ---- Second call ------------------------------------------------
        // pointer still < patternLength, should invoke escapeUtil.escape again
        tokenizer.escape("!", buf);

        // After second call pointer should be 2
        assertEquals(2, tokenizer.tokenStream.pointer);
        // Verify the interaction for the second character ('b' at index 1)
        verify(mockEscapeUtil).escape(eq("!"), eq(buf), eq('b'), eq(1));

        // ---- Third call -------------------------------------------------
        // pointer now equals patternLength (3) after this call, no further interaction
        tokenizer.escape("!", buf);

        // After third call pointer should be 3 (end of pattern)
        assertEquals(3, tokenizer.tokenStream.pointer);

        // No additional interaction with the mock beyond the two verified calls
        verifyNoMoreInteractions(mockEscapeUtil);
    }
}
