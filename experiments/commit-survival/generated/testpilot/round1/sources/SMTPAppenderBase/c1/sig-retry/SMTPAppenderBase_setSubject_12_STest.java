package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_STest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public ch.qos.logback.core.boolex.EventEvaluator<Object> getEvaluator() {
                return null; // not needed for this test
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Create a concrete PatternLayout, configure it and start it.
                PatternLayout<Object> layout = new PatternLayout<>();
                layout.setPattern(pattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };
        // Provide a context so that internal components can be started safely
        appender.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 1. Plain subject – no pattern layout should be created
        // -----------------------------------------------------------------
        appender.setSubject("Simple Subject");

        // Access the private 'subjectLayout' field via reflection
        Field subjectLayoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        subjectLayoutField.setAccessible(true);
        Object subjectLayout = subjectLayoutField.get(appender);

        // For a plain subject the layout must be null
        assertNull("subjectLayout should be null for a plain subject", subjectLayout);

        // -----------------------------------------------------------------
        // 2. Pattern subject – a PatternLayoutBase must be created and started
        // -----------------------------------------------------------------
        String pattern = "%logger %msg";
        appender.setSubject(pattern);

        // Retrieve the (now) created layout
        subjectLayout = subjectLayoutField.get(appender);
        assertNotNull("subjectLayout should be created for a pattern subject", subjectLayout);
        assertTrue("subjectLayout should be a PatternLayoutBase",
                subjectLayout instanceof PatternLayoutBase);

        // Verify that the layout has the correct pattern
        Field patternField = PatternLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(subjectLayout);
        assertEquals("PatternLayout should contain the supplied pattern", pattern, actualPattern);

        // Verify that the layout has been started (LifeCycle.isStarted() == true)
        assertTrue("PatternLayoutBase should be started after setSubject",
                ((LifeCycle) subjectLayout).isStarted());
    }
}
