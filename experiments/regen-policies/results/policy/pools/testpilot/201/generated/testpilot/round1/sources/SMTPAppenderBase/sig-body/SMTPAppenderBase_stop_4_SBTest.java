package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_stop_4_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the generic class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<>();

        // ---- supply a minimal Layout -------------------------------------------------
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }
        };
        layout.setContext(new ContextBase());
        layout.start();
        appender.setLayout(layout);

        // ---- supply a minimal EventEvaluator -----------------------------------------
        EventEvaluator<Object> evaluator = new EventEvaluator<Object>() {
            @Override
            public boolean evaluate(Object event) throws EvaluationException {
                return true;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };
        appender.setEvaluator(evaluator);

        // ---- start the appender ------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ---- invoke the method under test ---------------------------------------------
        appender.stop();

        // ---- verify the expected state ------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
