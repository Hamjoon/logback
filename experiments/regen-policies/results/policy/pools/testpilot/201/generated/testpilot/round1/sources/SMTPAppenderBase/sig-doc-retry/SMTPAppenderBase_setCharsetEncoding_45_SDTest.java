package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the protected {@code setCharsetEncoding} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Very small, functional implementation sufficient for the test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The context is required for a proper start; use the appender's context.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetCharsetEncoding() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default encoding before we change anything.
        Field defaultEncodingField = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        defaultEncodingField.setAccessible(true);
        String defaultEncoding = (String) defaultEncodingField.get(appender);
        assertEquals("UTF-8", defaultEncoding);

        Field defaultCharsetField = SMTPAppenderBase.class.getDeclaredField("charset");
        defaultCharsetField.setAccessible(true);
        Charset defaultCharset = (Charset) defaultCharsetField.get(appender);
        assertEquals(Charset.forName("UTF-8"), defaultCharset);

        // Set a new, valid charset encoding.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);

        // The internal fields must reflect the new value.
        String actualEncoding = (String) defaultEncodingField.get(appender);
        assertEquals(newEncoding, actualEncoding);

        Charset actualCharset = (Charset) defaultCharsetField.get(appender);
        assertEquals(Charset.forName(newEncoding), actualCharset);
    }
}
