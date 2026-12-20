package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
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
        // --- arrange ---------------------------------------------------------
        // pattern to be tokenised
        String pattern = "abc";
        // create a real TokenStream (its constructor accepts the pattern)
        TokenStream tokenStream = new TokenStream(pattern);
        // ensure pointer starts at 0 (default) and patternLength matches
        int patternLength = pattern.length();

        // mock the escape utility
        IEscapeUtil mockEscapeUtil = mock(IEscapeUtil.class);

        // create the OptionTokenizer instance (uses the default constructor)
        OptionTokenizer tokenizer = new OptionTokenizer();

        // inject the collaborators via reflection (fields are package‑private)
        setField(tokenizer, "tokenStream", tokenStream);
        setField(tokenizer, "pattern", pattern);
        setField(tokenizer, "patternLength", patternLength);
        setField(tokenizer, "escapeUtil", mockEscapeUtil);

        // buffer that will be passed to escape()
        StringBuffer sb = new StringBuffer();

        // --- act -------------------------------------------------------------
        tokenizer.escape("XYZ", sb);

        // --- assert ----------------------------------------------------------
        // after the call the tokenStream pointer must have advanced by one
        assertEquals(1, tokenStream.pointer);

        // verify that the escape util was invoked with the correct arguments:
        // escapeChars = "XYZ", buffer = sb, next char = 'a', pointer = 1
        verify(mockEscapeUtil, times(1))
                .escape(eq("XYZ"), eq(sb), eq('a'), eq(1));

        // ensure no other interactions with the mock
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    /**
     * Helper that sets a (possibly non‑public) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
