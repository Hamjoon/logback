package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test without pulling in the full logback‑classic module.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the object to exist for the reflection test.
        }

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Subject layout is not required for this test.
            return null;
        }
    }

    @Test
    public void testSetCharsetEncoding() throws Exception {
        // Use the concrete TestSMTPAppender (a subclass of SMTPAppenderBase) to avoid having to
        // implement the many abstract methods of SMTPAppenderBase.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default charset encoding is UTF-8 (as defined in CoreConstants).
        assertEquals(CoreConstants.UTF_8, getCharsetEncodingViaReflection(appender));

        // Change the charset encoding.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);

        // Verify that the new value has been stored.
        assertEquals(newEncoding, getCharsetEncodingViaReflection(appender));
    }

    /**
     * Helper that uses reflection to read the protected {@code charsetEncoding}
     * field defined in {@link SMTPAppenderBase}.
     */
    private static String getCharsetEncodingViaReflection(SMTPAppenderBase<?> appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        f.setAccessible(true);
        return (String) f.get(appender);
    }
}
