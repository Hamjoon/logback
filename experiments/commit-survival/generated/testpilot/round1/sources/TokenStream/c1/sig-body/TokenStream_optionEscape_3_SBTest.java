package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TokenStream_optionEscape_3_SBTest {

    @Test
    public void testOptionEscape() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a TokenStream with a known pattern and replace its
        // optionEscapeUtil with a Mockito mock so we can verify the call.
        // -----------------------------------------------------------------
        TokenStream ts = new TokenStream("abc"); // pattern length = 3
        IEscapeUtil mockEscapeUtil = Mockito.mock(IEscapeUtil.class);

        // inject the mock into the private field 'optionEscapeUtil'
        Field escapeUtilField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(ts, mockEscapeUtil);

        // also obtain a handle to the private 'pointer' field for later checks
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) Normal case: pointer < patternLength
        // -----------------------------------------------------------------
        StringBuffer sb = new StringBuffer();
        ts.optionEscape("x", sb);

        // after the call pointer must have been incremented once (0 -> 1)
        assertEquals("pointer should be incremented to 1", 1, pointerField.getInt(ts));

        // the mock must have received exactly one call with the expected arguments:
        // escapeChars = "x", buf = sb, next = 'a' (first char of pattern), pointer = 1
        verify(mockEscapeUtil, times(1))
                .escape(eq("x"), eq(sb), eq('a'), eq(1));

        // -----------------------------------------------------------------
        // 2) Edge case: pointer >= patternLength (nothing should happen)
        // -----------------------------------------------------------------
        // move pointer to the end of the pattern (3)
        pointerField.setInt(ts, 3);
        // reset mock interactions so we can verify that no new calls happen
        reset(mockEscapeUtil);
        sb.setLength(0); // clear buffer – its content is irrelevant for this part

        ts.optionEscape("y", sb);

        // pointer must stay unchanged
        assertEquals("pointer should remain at the end of the pattern", 3, pointerField.getInt(ts));

        // verify that escape was never invoked in this situation
        verifyNoInteractions(mockEscapeUtil);
    }
}
