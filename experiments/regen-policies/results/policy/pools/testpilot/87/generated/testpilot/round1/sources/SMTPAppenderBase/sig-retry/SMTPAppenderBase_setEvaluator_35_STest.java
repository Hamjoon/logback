package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_STest {

    /**
     * Verify that {@link SMTPAppenderBase#setEvaluator(EventEvaluator)} stores the supplied
     * evaluator and also injects the appender's {@link ch.qos.logback.core.Context} into it.
     */
    @Test
    public void testSetEvaluator() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a concrete (minimal) SMTPAppenderBase implementation
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            /**
             * Provide a minimal layout implementation required by the abstract
             * {@code makeNewToPatternLayout} method.
             */
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }
                };
            }

            /**
             * Provide a minimal layout implementation required by the abstract
             * {@code makeSubjectLayout} method (present in newer Logback versions).
             */
            @Override
            protected Layout<Object> makeSubjectLayout(String pattern) {
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }
                };
            }
        }

        TestSMTPAppender appender = new TestSMTPAppender();
        ContextBase ctx = new ContextBase();
        appender.setContext(ctx);

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // ----- act -----------------------------------------------------------
        appender.setEvaluator(mockEvaluator);

        // ----- assert ---------------------------------------------------------
        // 1. the evaluator field inside the appender must reference the mock we passed
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        Object fieldValue = evaluatorField.get(appender);
        assertSame("Evaluator field should contain the supplied instance", mockEvaluator, fieldValue);

        // 2. the evaluator must have received the appender's context
        Mockito.verify(mockEvaluator, Mockito.times(1)).setContext(ctx);
    }
}
