package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_STest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a real‑method mock of the abstract class so we can call the concrete
        // implementation of setSubject while avoiding the need for a full concrete subclass.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // The implementation of setSubject may need a Context (PatternLayoutBase uses it),
        // so we provide a minimal one.
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 1) Subject without any conversion pattern – the internal layout should be null.
        // --------------------------------------------------------------------
        appender.setSubject("Simple Subject");

        Field layoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        layoutField.setAccessible(true);
        Object layout = layoutField.get(appender);
        assertNull("subjectLayout must be null when the subject does not contain a '%'", layout);

        // --------------------------------------------------------------------
        // 2) Subject containing a conversion pattern – a PatternLayoutBase must be created.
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
