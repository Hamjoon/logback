package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and invoke {@code setSuffixPattern}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String buildHeader(Object event) {
            return "";
        }

        @Override
        protected String buildFooter(Object event) {
            return "";
        }

        @Override
        protected String buildMessage(Object event) {
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // For testing purposes we can return a constant severity.
            return 6; // INFO severity as defined by SyslogAppenderBase
        }
    }

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Arrange: create a concrete appender and give it a context (required for layout start)
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setContext(new ContextBase());

        // Act: set a suffix pattern
        String pattern = "%msg%n";
        appender.setSuffixPattern(pattern);

        // Assert: the private field 'suffixPattern' must contain the supplied value
        Field suffixPatternField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixPatternField.setAccessible(true);
        assertEquals("The suffixPattern field should be set to the supplied value",
                pattern, suffixPatternField.get(appender));

        // Assert: a Layout must have been created, be a PatternLayout and hold the same pattern
        Field layoutField = SyslogAppenderBase.class.getDeclaredField("suffixPatternLayout");
        layoutField.setAccessible(true);
        Object layoutObj = layoutField.get(appender);
        assertNotNull("suffixPatternLayout should be instantiated", layoutObj);
        assertTrue("suffixPatternLayout should be a PatternLayout", layoutObj instanceof PatternLayout);
        PatternLayout layout = (PatternLayout) layoutObj;
        assertEquals("PatternLayout should contain the same pattern", pattern, layout.getPattern());
        assertTrue("PatternLayout should be started after setSuffixPattern", layout.isStarted());
    }
}
