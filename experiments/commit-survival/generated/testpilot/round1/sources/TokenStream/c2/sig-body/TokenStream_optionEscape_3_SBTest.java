package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

public class TokenStream_optionEscape_3_SBTest {

    @Test
    public void testOptionEscape() throws Exception {
        // Arrange: create a TokenStream with a known pattern
        TokenStream ts = new TokenStream("AB");

        // Replace the internal escape util with a mock
        IEscapeUtil mockEscape = Mockito.mock(IEscapeUtil.class);
        Field escapeField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        escapeField.setAccessible(true);
        escapeField.set(ts, mockEscape);

        // Ensure the pointer starts at 0 (default after construction)
        StringBuffer sb = new StringBuffer();

        // Act: invoke optionEscape
        ts.optionEscape("ESC", sb);

        // Assert: the mock escape util should have been called with the correct arguments
        // The next character is 'A' and the pointer after increment is 1
        Mockito.verify(mockEscape).escape(eq("ESC"), eq(sb), eq('A'), eq(1));

        // Also verify that the internal pointer has been advanced to 1
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int pointer = (int) pointerField.get(ts);
        assertEquals(1, pointer);
    }
}
