package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TokenStream_escape_2_SBTest {

    @Test
    public void testEscape() throws Exception {
        // ----- setup a TokenStream with a known pattern -----
        String pattern = "xyz";
        TokenStream ts = new TokenStream(pattern); // public ctor exists in Logback

        // ----- inject a mock IEscapeUtil into the TokenStream -----
        IEscapeUtil mockEscapeUtil = mock(IEscapeUtil.class);
        Field escapeUtilField = TokenStream.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(ts, mockEscapeUtil);

        // ----- ensure pointer starts at 0 (first character) -----
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 0);

        // ----- also expose patternLength (normally set in ctor) -----
        Field lengthField = TokenStream.class.getDeclaredField("patternLength");
        lengthField.setAccessible(true);
        lengthField.setInt(ts, pattern.length());

        // ----- first call: pointer < patternLength -----
        StringBuffer buf = new StringBuffer();
        String escapeChars = "\\";               // any non‑null string – the mock will just receive it
        ts.escape(escapeChars, buf);

        // Verify that the mock was called with the expected arguments:
        //   - escapeChars we passed
        //   - the same StringBuffer instance
        //   - the first character of the pattern ('x')
        //   - pointer value after increment (should be 1)
        verify(mockEscapeUtil, times(1))
                .escape(eq(escapeChars), eq(buf), eq('x'), eq(1));

        // The buffer should still be empty because the mock does not modify it
        assertEquals(0, buf.length());

        // ----- second call: pointer == patternLength (no more chars) -----
        // Move pointer to the end of the pattern
        pointerField.setInt(ts, pattern.length());

        // Reset mock interactions to isolate the second call
        reset(mockEscapeUtil);
        buf.setLength(0); // clear buffer just in case

        ts.escape(escapeChars, buf);

        // Verify that escapeUtil.escape was NOT invoked when pointer is out of range
        verifyNoInteractions(mockEscapeUtil);
        // Buffer must remain unchanged
        assertEquals(0, buf.length());
    }
}
