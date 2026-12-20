package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SMTPAppenderBase_stop_4_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that provides
     * the only abstract method {@code getSubjectLayout()} required for the test.
     */
    private static class MinimalSMTPAppender<E> extends SMTPAppenderBase<E> {
        @Override
        protected Layout<E> getSubjectLayout() {
            // Return a very simple layout that produces an empty subject.
            return new Layout<E>() {
                @Override
                public String doLayout(E event) {
                    return "";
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

                @Override
                public void setContext(ContextBase context) {
                    // no‑op
                }

                @Override
                public ContextBase getContext() {
                    return null;
                }

                @Override
                public void setName(String name) {
                    // no‑op
                }

                @Override
                public String getName() {
                    return null;
                }
            };
        }
    }

    @Test
    public void testStop() {
        // ---- create a concrete instance of the generic class --------------------
        SMTPAppenderBase<Object> appender = new MinimalSMTPAppender<>();

        // ---- supply a minimal Layout -------------------------------------------
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No converters are needed for this test.
                return Collections.emptyMap();
            }
        };
        layout.setContext(new ContextBase());
        layout.start();
        appender.setLayout(layout);

        // ---- supply a minimal EventEvaluator ------------------------------------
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

            @Override
            public void setName(String name) {
                // no‑op
            }
        };
        appender.setEvaluator(evaluator);

        // ---- start the appender -------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ---- invoke the method under test ----------------------------------------
        appender.stop();

        // ---- verify the expected state -------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
