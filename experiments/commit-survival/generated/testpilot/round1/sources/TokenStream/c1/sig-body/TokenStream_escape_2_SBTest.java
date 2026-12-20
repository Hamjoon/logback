package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TokenStream_escape_2_SBTest {

    @Test
    public void testEscape() throws Exception {
        // Prepare a TokenStream with a known pattern
        TokenStream ts = new TokenStream("abc"); // pattern length = 3

        // Replace the internal escapeUtil with a Mockito mock
        IEscapeUtil mockEscapeUtil = Mockito.mock(IEscapeUtil.class);
        Field escapeUtilField = TokenStream.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(ts, mockEscapeUtil);

        // Ensure the pointer starts at 0
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 0);

        // First call: pointer < patternLength, should delegate to escapeUtil
        StringBuffer sb = new StringBuffer();
        String escapeChars = "\\"; // any non‑null string
        ts.escape(escapeChars, sb);

        // Verify that escapeUtil.escape was called with the correct arguments
        // next character should be 'a' and pointer after increment should be 1
        Mockito.verify(mockEscapeUtil).escape(escapeChars, sb, 'a', 1);

        // Verify that the internal pointer was incremented
        int pointerAfterFirstCall = pointerField.getInt(ts);
        assertEquals(1, pointerAfterFirstCall);

        // Reset mock to verify the second scenario cleanly
        Mockito.reset(mockEscapeUtil);

        // Move pointer to the end of the pattern (pointer == patternLength)
        Field patternLengthField = TokenStream.class.getDeclaredField("patternLength");
        patternLengthField.setAccessible(true);
        int patternLength = patternLengthField.getInt(ts);
        pointerField.setInt(ts, patternLength);

        // Second call: pointer >= patternLength, escape should do nothing
        ts.escape(escapeChars, sb);

        // No interaction with escapeUtil should have occurred
        Mockito.verifyZeroInteractions(mockEscapeUtil);

        // Buffer should remain unchanged
        assertEquals("", sb.toString());
    }
}
