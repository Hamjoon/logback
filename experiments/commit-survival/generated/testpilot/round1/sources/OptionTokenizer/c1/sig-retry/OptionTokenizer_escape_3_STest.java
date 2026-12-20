package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.parser.TokenStream;
// Use TokenStream.TokenizerState.
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link OptionTokenizer#escape(String, StringBuffer)}.
 */
public class OptionTokenizer_escape_3_STest {

    @Test
    public void testEscape() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a dummy TokenStream – the concrete pattern is irrelevant for this test.
        TokenStream dummyStream = new TokenStream("dummy");
        OptionTokenizer tokenizer = new OptionTokenizer(dummyStream);

        // Mock the IEscapeUtil that OptionTokenizer delegates to.
        IEscapeUtil mockEscapeUtil = Mockito.mock(IEscapeUtil.class);
        // When the mock's escape method is invoked, prepend a marker to the buffer.
        Mockito.doAnswer(invocation -> {
            String escapeChars = invocation.getArgument(0);
            StringBuffer buf = invocation.getArgument(1);
            // char escapeChar = invocation.getArgument(2);
            // int startPos = invocation.getArgument(3);
            buf.insert(0, "MARKER-");
            // also assert that the escapeChars received are the ones we passed.
            assertEquals("abc", escapeChars);
            return null;
        }).when(mockEscapeUtil).escape(
                Mockito.anyString(),
                Mockito.any(StringBuffer.class),
                Mockito.anyChar(),
                Mockito.anyInt()
        );

        // Inject the mock into the tokenizer via reflection (the field is private).
        Field escapeUtilField = OptionTokenizer.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(tokenizer, mockEscapeUtil);

        String escapeChars = "abc";
        StringBuffer buffer = new StringBuffer("aXbYcZ");

        // Act ----------------------------------------------------------------
        tokenizer.escape(escapeChars, buffer);

        // Assert -------------------------------------------------------------
        // Verify that the mock's escape method was called exactly once with the same arguments.
        Mockito.verify(mockEscapeUtil, Mockito.times(1)).escape(
                Mockito.eq(escapeChars),
                Mockito.eq(buffer),
                Mockito.anyChar(),
                Mockito.anyInt()
        );

        // The mock prepended "MARKER-" to the buffer, so we expect that prefix.
        assertEquals("MARKER-aXbYcZ", buffer.toString());
    }
}
