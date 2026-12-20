package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

public class TokenStream_escape_2_SBTest {

    @Test
    public void testEscape() throws Exception {
        // Arrange: a TokenStream with a single‑character pattern
        TokenStream ts = new TokenStream("Z");

        // Mock the IEscapeUtil that TokenStream delegates to
        IEscapeUtil mockEscape = Mockito.mock(IEscapeUtil.class);
        Mockito.doAnswer(invocation -> {
            String escapeChars = invocation.getArgument(0);
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            int pointer = invocation.getArgument(3);
            // Simulate an escape implementation that appends a recognisable string
            buf.append("escaped:").append(escapeChars).append(':').append(next).append(':').append(pointer);
            return null;
        }).when(mockEscape).escape(Mockito.anyString(),
                                   Mockito.any(StringBuffer.class),
                                   Mockito.anyChar(),
                                   Mockito.anyInt());

        // Inject the mock into the TokenStream instance via reflection
        Field escapeUtilField = TokenStream.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(ts, mockEscape);

        // Act: call the method under test
        StringBuffer sb = new StringBuffer();
        ts.escape("E", sb);

        // Assert: the mock was invoked with the expected arguments
        Mockito.verify(mockEscape, Mockito.times(1))
               .escape(Mockito.eq("E"), Mockito.eq(sb), Mockito.eq('Z'), Mockito.eq(1));

        // And the StringBuffer contains the data produced by the mock
        assertEquals("escaped:E:Z:1", sb.toString());
    }
}
