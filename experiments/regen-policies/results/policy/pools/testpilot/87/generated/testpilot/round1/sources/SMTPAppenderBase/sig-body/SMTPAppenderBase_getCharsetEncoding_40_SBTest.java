package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getCharsetEncoding()}.
 * The test creates a mock of the abstract {@code SMTPAppenderBase}
 * that calls real methods for non‑abstract members, sets a charset
 * via the public setter and verifies that the getter returns the
 * expected value. It also checks the default (unset) state.
 */
public class SMTPAppenderBase_getCharsetEncoding_40_SBTest {

    @Test
    public void testGetCharsetEncoding() {
        // Create a mock that calls real methods for concrete methods
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Default value should be null (no charset set)
        assertNull("Charset encoding should be null before it is set", appender.getCharsetEncoding());

        // 2. After setting a value, the getter must return the same value
        String expected = "UTF-8";
        appender.setCharsetEncoding(expected);
        assertEquals("Charset encoding should match the value set via setCharsetEncoding",
                     expected, appender.getCharsetEncoding());
    }
}
