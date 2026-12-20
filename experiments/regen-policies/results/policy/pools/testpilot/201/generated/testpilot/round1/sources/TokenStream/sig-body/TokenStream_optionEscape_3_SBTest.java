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
        // Create a TokenStream with a known pattern
        TokenStream ts = new TokenStream("abc");

        // Mock the escape utility that TokenStream uses internally
        IEscapeUtil mockEscapeUtil = mock(IEscapeUtil.class);

        // Inject the mock into the TokenStream instance via reflection
        Field utilField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        utilField.setAccessible(true);
        utilField.set(ts, mockEscapeUtil);

        // Access the private pointer field so we can control its value
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: pointer is within the pattern length (should invoke escape)
        // -----------------------------------------------------------------
        pointerField.setInt(ts, 0); // start at the first character
        StringBuffer buf = new StringBuffer();
        String escapeChars = "xyz";

        // Call the method under test
        ts.optionEscape(escapeChars, buf);

        // Verify that the mock's escape method was called with the expected arguments:
        // - the same escapeChars string,
        // - the same StringBuffer instance,
        // - the next character from the pattern ('a'),
        // - the pointer value after it has been incremented (1)
        verify(mockEscapeUtil).escape(eq(escapeChars), eq(buf), eq('a'), eq(1));

        // -----------------------------------------------------------------
        // Scenario 2: pointer is at or beyond the pattern length (no call)
        // -----------------------------------------------------------------
        // Reset interactions on the mock
        reset(mockEscapeUtil);

        // Move pointer to the end of the pattern
        pointerField.setInt(ts, 3); // pattern length is 3 ("abc")

        // Call the method again; it should *not* invoke the escape util
        ts.optionEscape(escapeChars, buf);

        // Verify that no further interactions occurred
        verifyZeroInteractions(mockEscapeUtil);
    }
}
