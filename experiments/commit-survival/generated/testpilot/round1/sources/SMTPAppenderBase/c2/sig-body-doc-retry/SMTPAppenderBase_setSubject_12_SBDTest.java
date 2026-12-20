package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBDTest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            // The abstract method that was missing in the original test
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // initialise the layout with the same context as the appender
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // 1. Verify that a normal (non‑null) subject is stored correctly
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        String actualSubject = (String) subjectField.get(appender);
        assertEquals(
                "The subjectStr field should contain the value passed to setSubject()",
                expectedSubject,
                actualSubject
        );

        // 2. Verify that setting the subject to null results in a null field value
        appender.setSubject(null);
        assertNull(
                "The subjectStr field should be null after setSubject(null)",
                subjectField.get(appender)
        );
    }
}
