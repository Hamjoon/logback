package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TokenStream_escape_2_SBTest {

    @Test
    public void testEscape() throws Exception {
        // ----- Scenario 1 : pointer < patternLength -----
        // pattern "AB", pointer starts at 0
        TokenStream ts = new TokenStream("AB");

        // replace the real escapeUtil with a mock
        IEscapeUtil mockEscapeUtil = Mockito.mock(IEscapeUtil.class);
        Field escapeUtilField = TokenStream.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(ts, mockEscapeUtil);

        // invoke escape – it should read the first character ('A')
        StringBuffer buf = new StringBuffer();
        ts.escape("xyz", buf);

        // verify that the mock was called with the expected arguments
        Mockito.verify(mockEscapeUtil).escape(
                Mockito.eq("xyz"),
                Mockito.eq(buf),
                Mockito.eq('A'),          // the character read from the pattern
                Mockito.eq(1)             // pointer value after it has been incremented
        );

        // verify that the internal pointer has indeed been advanced to 1
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int pointerAfterFirstCall = (int) pointerField.get(ts);
        assertEquals(1, pointerAfterFirstCall);

        // ----- Scenario 2 : pointer >= patternLength -----
        // move pointer to the end of the pattern (2)
        pointerField.set(ts, 2);
        buf.setLength(0);                     // clear buffer
        Mockito.reset(mockEscapeUtil);        // reset interactions

        // invoke escape again – nothing should happen because we are at the end
        ts.escape("xyz", buf);

        // the mock must not have been invoked
        Mockito.verifyZeroInteractions(mockEscapeUtil);
        // buffer must stay empty
        assertEquals(0, buf.length());
    }
}
