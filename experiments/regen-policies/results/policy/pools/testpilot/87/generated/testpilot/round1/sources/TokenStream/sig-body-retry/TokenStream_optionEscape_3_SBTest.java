package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TokenStream_optionEscape_3_SBTest {

    @Test
    public void testOptionEscape() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a TokenStream instance with a known pattern and internal state
        // --------------------------------------------------------------------
        // TokenStream does not have a no‑arg constructor; use the one that accepts a pattern.
        TokenStream ts = new TokenStream("");

        // pattern = "ab"
        Field patternField = TokenStream.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(ts, "ab");

        // patternLength = 2
        Field lengthField = TokenStream.class.getDeclaredField("patternLength");
        lengthField.setAccessible(true);
        lengthField.setInt(ts, 2);

        // pointer = 0 (start of the pattern)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, 0);

        // --------------------------------------------------------------------
        // Mock the IEscapeUtil used by optionEscape
        // --------------------------------------------------------------------
        IEscapeUtil mockEscape = Mockito.mock(IEscapeUtil.class);
        // make the mock append a recognisable token to the buffer
        Mockito.doAnswer(invocation -> {
            String escapeChars = invocation.getArgument(0);
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            int ptr = invocation.getArgument(3);
            buf.append('[').append(escapeChars).append(':').append(next).append(':').append(ptr).append(']');
            return null;
        }).when(mockEscape).escape(Mockito.anyString(),
                                   Mockito.any(StringBuffer.class),
                                   Mockito.anyChar(),
                                   Mockito.anyInt());

        // inject the mock into the TokenStream
        Field utilField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        utilField.setAccessible(true);
        utilField.set(ts, mockEscape);

        // --------------------------------------------------------------------
        // First call – pointer is within the pattern, escape should be invoked
        // --------------------------------------------------------------------
        StringBuffer sb = new StringBuffer();
        ts.optionEscape("E", sb);

        // pointer must have been incremented (0 -> 1)
        assertEquals(1, pointerField.getInt(ts));

        // buffer must contain the token produced by the mock
        assertEquals("[E:a:1]", sb.toString());

        // verify that escape was called exactly once with the expected arguments
        Mockito.verify(mockEscape, Mockito.times(1))
               .escape(Mockito.eq("E"), Mockito.same(sb), Mockito.eq('a'), Mockito.eq(1));

        // --------------------------------------------------------------------
        // Second call – set pointer to the end of the pattern, escape must NOT be called
        // --------------------------------------------------------------------
        pointerField.setInt(ts, 2); // pointer == patternLength
        ts.optionEscape("E", sb);

        // pointer should stay unchanged
        assertEquals(2, pointerField.getInt(ts));

        // buffer must remain unchanged
        assertEquals("[E:a:1]", sb.toString());

        // escape must still have been called only once in total
        Mockito.verify(mockEscape, Mockito.times(1))
               .escape(Mockito.anyString(),
                       Mockito.any(StringBuffer.class),
                       Mockito.anyChar(),
                       Mockito.anyInt());
    }
}
