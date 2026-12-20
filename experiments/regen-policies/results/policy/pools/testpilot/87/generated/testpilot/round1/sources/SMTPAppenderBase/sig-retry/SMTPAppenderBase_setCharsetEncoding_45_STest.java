package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_STest {

    /**
     * Tests that {@link SMTPAppenderBase#setCharsetEncoding(String)} correctly stores a valid charset,
     * clears the fields when {@code null} is supplied and reports an error for an invalid charset.
     */
    @Test
    public void testSetCharsetEncoding() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete test subclass of the abstract SMTPAppenderBase.
        // --------------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            // capture error messages for verification
            String errorMessage = null;
            Throwable errorThrowable = null;

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            public Layout<Object> getSubjectLayout() {
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }

            @Override
            public void addError(String msg) {
                this.errorMessage = msg;
            }

            @Override
            public void addError(String msg, Throwable ex) {
                this.errorMessage = msg;
                this.errorThrowable = ex;
            }
        }

        TestSMTPAppender appender = new TestSMTPAppender();

        // --------------------------------------------------------------------
        // 2. Valid charset – fields must be set accordingly.
        // --------------------------------------------------------------------
        appender.setCharsetEncoding("UTF-8");

        Field fEncoding = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        fEncoding.setAccessible(true);
        assertEquals("UTF-8", fEncoding.get(appender));

        Field fCharset = SMTPAppenderBase.class.getDeclaredField("charset");
        fCharset.setAccessible(true);
        assertEquals(Charset.forName("UTF-8"), fCharset.get(appender));

        // --------------------------------------------------------------------
        // 3. Null charset – both fields should be cleared.
        // --------------------------------------------------------------------
        appender.setCharsetEncoding(null);

        assertNull(fEncoding.get(appender));
        assertNull(fCharset.get(appender));

        // --------------------------------------------------------------------
        // 4. Invalid charset – an error must be reported and internal fields stay null.
        // --------------------------------------------------------------------
        appender.setCharsetEncoding("THIS_IS_NOT_A_CHARSET");

        // The private charset field must remain null because the charset could not be resolved.
        assertNull(fCharset.get(appender));

        // The overridden addError should have captured a message containing the bad charset name.
        assertNotNull(appender.errorMessage);
        assertThat(appender.errorMessage, org.hamcrest.Matchers.containsString("THIS_IS_NOT_A_CHARSET"));
        // The throwable should be a subclass of IllegalArgumentException (or UnsupportedCharsetException)
        assertNotNull(appender.errorThrowable);
        assertTrue(appender.errorThrowable instanceof IllegalArgumentException ||
                   appender.errorThrowable instanceof java.nio.charset.UnsupportedCharsetException);
    }
}
