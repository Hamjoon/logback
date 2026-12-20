package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link JaninoEventEvaluatorBase}.
 */
public class JaninoEventEvaluatorBase_start_1_SBTest {

    /**
     * A concrete subclass that supplies the minimal information required by
     * {@link JaninoEventEvaluatorBase#start()} and records whether {@code addError}
     * has been invoked.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

        private boolean errorCalled = false;
        private String errorMessage = null;
        private Throwable errorThrowable = null;

        @Override
        protected String getDecoratedExpression() {
            // a trivially true expression – the actual content is irrelevant for this test
            return "1 == 1";
        }

        @Override
        protected String[] getParameterNames() {
            return new String[0];
        }

        @Override
        protected Class[] getParameterTypes() {
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            // No parameters are used in the expression, so return an empty array.
            return new Object[0];
        }

        @Override
        public void addError(String msg) {
            errorCalled = true;
            errorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorCalled = true;
            errorMessage = msg;
            errorThrowable = ex;
        }

        public boolean isErrorCalled() {
            return errorCalled;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public Throwable getErrorThrowable() {
            return errorThrowable;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create a mock Context and a concrete evaluator instance
        Context mockContext = Mockito.mock(Context.class);
        TestEvaluator evaluator = new TestEvaluator();
        evaluator.setContext(mockContext);

        // Act: invoke the method under test
        evaluator.start();

        // Assert: the evaluator should be started
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Assert: a ScriptEvaluator should have been created (field is protected)
        Field scriptEvaluatorField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        scriptEvaluatorField.setAccessible(true);
        Object scriptEvaluator = scriptEvaluatorField.get(evaluator);
        assertNotNull("scriptEvaluator must be non‑null after start()", scriptEvaluator);

        // Assert: no error should have been reported
        assertFalse("addError must not have been called", evaluator.isErrorCalled());
        assertNull("Error message must be null", evaluator.getErrorMessage());
        assertNull("Error throwable must be null", evaluator.getErrorThrowable());
    }
}
