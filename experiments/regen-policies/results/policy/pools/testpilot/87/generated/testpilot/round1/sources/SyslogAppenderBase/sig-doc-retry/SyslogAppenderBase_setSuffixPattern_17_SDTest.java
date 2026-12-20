package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and invoke the protected {@code setSuffixPattern} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected String buildMessage(Object eventObject) {
            return null;
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // any valid severity works for the test – INFO is a sensible default
            return Severity.INFO;
        }
    }

    @Test
    public void testSetSuffixPattern() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete appender and give it a context (required
        // for the internal PatternLayout that setSuffixPattern creates).
        // --------------------------------------------------------------------
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // Act – set a non‑null suffix pattern.
        // --------------------------------------------------------------------
        String pattern = "%msg%n";
        appender.setSuffixPattern(pattern);

        // --------------------------------------------------------------------
        // Assert – the private fields have been updated correctly.
        // --------------------------------------------------------------------
        Field suffixPatternField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixPatternField.setAccessible(true);
        assertEquals("suffixPattern field should contain the pattern we set",
                pattern, suffixPatternField.get(appender));

        Field layoutField = SyslogAppenderBase.class.getDeclaredField("suffixPatternLayout");
        layoutField.setAccessible(true);
        Object layoutObj = layoutField.get(appender);
        assertNotNull("suffixPatternLayout should be created for a non‑null pattern", layoutObj);
        assertTrue("suffixPatternLayout should be a PatternLayout instance",
                layoutObj instanceof PatternLayout);
        PatternLayout layout = (PatternLayout) layoutObj;
        assertEquals("PatternLayout should be configured with the supplied pattern",
                pattern, layout.getPattern());

        // --------------------------------------------------------------------
        // Act – set a null suffix pattern and verify the fields are cleared.
        // --------------------------------------------------------------------
        appender.setSuffixPattern(null);

        assertNull("suffixPattern field should be null after setting null pattern",
                suffixPatternField.get(appender));
        assertNull("suffixPatternLayout should be cleared after setting null pattern",
                layoutField.get(appender));
    }
}
