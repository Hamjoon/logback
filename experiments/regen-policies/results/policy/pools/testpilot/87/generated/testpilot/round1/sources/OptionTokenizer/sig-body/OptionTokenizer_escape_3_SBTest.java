package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionTokenizer_escape_3_SBTest {

    @Test
    public void testEscape() throws Exception {
        // ----- setup -----
        // pattern with two characters
        String pattern = "AB";
        TokenStream tokenStream = new TokenStream(pattern); // pointer starts at 0
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        // mock the escape util and inject it via reflection
        IEscapeUtil mockEscapeUtil = mock(IEscapeUtil.class);
        Field escapeUtilField = OptionTokenizer.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(tokenizer, mockEscapeUtil);

        // ----- first escape call (pointer = 0) -----
        StringBuffer sb1 = new StringBuffer();
        tokenizer.escape("xyz", sb1);

        // pointer should have advanced to 1
        assertEquals(1, tokenStream.pointer);
        // verify that the mock was called with the expected arguments
        verify(mockEscapeUtil).escape(eq("xyz"), eq(sb1), eq('A'), eq(1));

        // ----- second escape call (pointer = 1) -----
        StringBuffer sb2 = new StringBuffer();
        tokenizer.escape("xyz", sb2);

        // pointer should now be at the end of the pattern (2)
        assertEquals(2, tokenStream.pointer);
        verify(mockEscapeUtil).escape(eq("xyz"), eq(sb2), eq('B'), eq(2));

        // ----- third escape call (pointer == patternLength) -----
        StringBuffer sb3 = new StringBuffer();
        tokenizer.escape("xyz", sb3);

        // pointer must stay unchanged
        assertEquals(2, tokenStream.pointer);
        // no further interaction with the mock escape util
        verifyNoMoreInteractions(mockEscapeUtil);
    }
}
