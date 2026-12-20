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
        OptionTokenizer tokenizer = new OptionTokenizer(pattern, mockEscapeUtil);
        // tokenStream is package‑private, we can access it directly because the test is in the same package
        tokenizer.tokenStream.pointer = 0; // point to the first character

        StringBuffer buf = new StringBuffer();

        // Act – first call: pointer < patternLength, should invoke escapeUtil.escape
        tokenizer.escape("!", buf);

        // Assert – verify that escapeUtil.escape was called with the expected arguments
        // after the call tokenStream.pointer should have been incremented to 1
        assertEquals(1, tokenizer.tokenStream.pointer);
        // The buffer is unchanged because the mock does not modify it
        assertEquals(0, buf.length());

        // Verify the exact interaction
        verify(mockEscapeUtil, times(1))
                .escape(eq("!"), eq(buf), eq('a'), eq(1));

        // Act – second call: pointer now equals patternLength, should NOT invoke escapeUtil.escape
        tokenizer.escape("!", buf);

        // Assert – pointer should stay at patternLength (3) after the second call
        assertEquals(3, tokenizer.tokenStream.pointer);
        // No additional interaction with the mock
        verifyNoMoreInteractions(mockEscapeUtil);
    }
}
