package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_STest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a concrete instance of the abstract base class, providing the required
        // makeNewToPatternLayout implementation.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Minimal concrete PatternLayoutBase implementation sufficient for the test.
                PatternLayoutBase<Object> pl = new PatternLayoutBase<Object>() {
                    @Override
                    protected CompositeConverter<Object> buildCompositeConverter(String name) {
                        // The converter is not needed for this test, so we return null.
                        return null;
                    }
                };
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }
        };

        // Provide a context – required for layout creation/startup
        appender.setContext(new ContextBase());

        // ---------- Case 1: plain subject (no pattern) ----------
        String plainSubject = "Simple subject line";
        appender.setSubject(plainSubject);

        // Verify the private 'subject' field holds the exact value
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subject");
        subjectField.setAccessible(true);
        assertEquals(plainSubject, subjectField.get(appender));

        // Verify that no layout is created for a plain subject
        Field layoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        layoutField.setAccessible(true);
        assertNull("subjectLayout should be null when subject contains no pattern", layoutField.get(appender));

        // ---------- Case 2: pattern subject (contains '%') ----------
        String patternSubject = "Alert from %logger - %msg";
        appender.setSubject(patternSubject);

        // Verify the subject field is updated
        assertEquals(patternSubject, subjectField.get(appender));

        // Verify a layout is created and started
        Object layoutObj = layoutField.get(appender);
        assertNotNull("subjectLayout should be created when subject contains a pattern", layoutObj);
        assertTrue("subjectLayout should be an instance of Layout", layoutObj instanceof Layout);
        Layout<?> layout = (Layout<?>) layoutObj;
        assertTrue("subjectLayout should be started", layout.isStarted());

        // Verify the layout is a PatternLayoutBase and holds the correct pattern
        assertTrue("subjectLayout should be a PatternLayoutBase", layout instanceof PatternLayoutBase);
        Field patternField = PatternLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals(patternSubject, patternField.get(layout));
    }
}
