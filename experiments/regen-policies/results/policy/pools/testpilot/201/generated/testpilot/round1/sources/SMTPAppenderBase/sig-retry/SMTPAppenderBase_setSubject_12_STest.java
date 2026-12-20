package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that simply
     * discards the logging event. This allows us to test the non‑abstract
     * behaviour (the {@code setSubject} method) without pulling in the full
     * Logback stack.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the base class functionality for the test
        }
    }

    @Test
    public void testSetSubject() throws Exception {
        // --------------------------------------------------------------------
        // 1) Create a real instance of the appender and give it a Context.
        // --------------------------------------------------------------------
        MinimalSMTPAppender appender = new MinimalSMTPAppender();
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 2) Subject without any conversion pattern – the internal layout should be null.
        // --------------------------------------------------------------------
        appender.setSubject("Simple Subject");

        Field layoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        layoutField.setAccessible(true);
        Object layout = layoutField.get(appender);
        assertNull("subjectLayout must be null when the subject does not contain a '%'", layout);

        // --------------------------------------------------------------------
        // 3) Subject containing a conversion pattern – a PatternLayoutBase must be created.
        // --------------------------------------------------------------------
        String pattern = "Alert: %msg";
        appender.setSubject(pattern);

        Object layout2 = layoutField.get(appender);
        assertNotNull("subjectLayout must be created when the subject contains a '%'", layout2);
        assertTrue("subjectLayout should be an instance of PatternLayoutBase",
                layout2 instanceof PatternLayoutBase);

        // Verify that the pattern stored in the layout matches the supplied string.
        // PatternLayoutBase stores the pattern in a private field named "pattern".
        Field patternField = PatternLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String storedPattern = (String) patternField.get(layout2);
        assertEquals("The pattern stored in the layout must match the subject string",
                pattern, storedPattern);
    }
}
