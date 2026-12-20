// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code postHandle} method of {@link RefContainerDependencyAnalyser}.
 * The method should add an error when the model popped from the
 * {@link ModelInterpretationContext} differs from the model supplied to the call.
 */
public class RefContainerDependencyAnalyser_postHandle_3_SBTest {

    /**
     * Subclass that captures the error message passed to {@code addError}.
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {
        String errorMessage;

        TestAnalyser() {
            // RefContainerDependencyAnalyser expects a Context and a Class<?> in its constructor.
            super(Mockito.mock(Context.class), RefContainerDependencyAnalyser.class);
        }

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------
        // Scenario 1: the popped model is different – an error must be recorded.
        // --------------------------------------------------------------
        Model expectedModel = Mockito.mock(Model.class);
        Model poppedModel   = Mockito.mock(Model.class);
        Mockito.when(expectedModel.toString()).thenReturn("expectedModel");
        Mockito.when(poppedModel.toString()).thenReturn("poppedModel");

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.popModel()).thenReturn(poppedModel);

        TestAnalyser analyser = new TestAnalyser();
        analyser.postHandle(mic, expectedModel);

        assertEquals(
                "Popped model [poppedModel] different than expected [expectedModel]",
                analyser.errorMessage
        );

        // --------------------------------------------------------------
        // Scenario 2: the popped model is the same instance – no error should be recorded.
        // --------------------------------------------------------------
        Model sameModel = Mockito.mock(Model.class);
        Mockito.when(sameModel.toString()).thenReturn("sameModel");

        ModelInterpretationContext mic2 = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic2.popModel()).thenReturn(sameModel);

        TestAnalyser analyser2 = new TestAnalyser();
        analyser2.postHandle(mic2, sameModel);

        assertNull(
                "No error should be recorded when the popped model matches the supplied model",
                analyser2.errorMessage
        );
    }
}
