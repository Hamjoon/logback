package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link IfModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 * The test covers the three possible execution paths:
 * <ul>
 *   <li>empty model stack – an error is recorded</li>
 *   <li>non‑empty stack but top element is not the expected {@code IfModel} – a warning is recorded</li>
 *   <li>non‑empty stack and top element is the expected {@code IfModel} – the model is popped</li>
 * </ul>
 */
public class IfModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // 1. mic.isModelStackEmpty() == true  → addError is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micEmpty.isModelStackEmpty()).thenReturn(true);
        IfModel ifModel = Mockito.mock(IfModel.class);
        Context ctx = Mockito.mock(Context.class);
        TestableIfModelHandler handlerEmpty = new TestableIfModelHandler(ctx);

        handlerEmpty.postHandle(micEmpty, ifModel);

        assertNotNull("An error should have been recorded when the model stack is empty.", handlerEmpty.errorMessage);
        assertNull("No warning should be recorded in this case.", handlerEmpty.warnMessage);

        // -----------------------------------------------------------------
        // 2. mic.isModelStackEmpty() == false, peekModel() returns a different object → addWarn is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micWrongTop = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micWrongTop.isModelStackEmpty()).thenReturn(false);
        Model otherModel = Mockito.mock(Model.class); // a model that is NOT the expected IfModel
        Mockito.when(micWrongTop.peekModel()).thenReturn(otherModel);
        TestableIfModelHandler handlerWrongTop = new TestableIfModelHandler(ctx);

        handlerWrongTop.postHandle(micWrongTop, ifModel);

        assertNull("No error should be recorded when the stack is non‑empty.", handlerWrongTop.errorMessage);
        assertThat("A warning should be recorded when the top of the stack is not the expected IfModel.",
                handlerWrongTop.warnMessage,
                Matchers.containsString(
                        "The object [" + otherModel + "] on the top the of the stack is not the expected [" + ifModel));

        // -----------------------------------------------------------------
        // 3. mic.isModelStackEmpty() == false, peekModel() returns the same IfModel → popModel() is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micCorrectTop = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micCorrectTop.isModelStackEmpty()).thenReturn(false);
        Mockito.when(micCorrectTop.peekModel()).thenReturn(ifModel);
        TestableIfModelHandler handlerCorrectTop = new TestableIfModelHandler(ctx);

        handlerCorrectTop.postHandle(micCorrectTop, ifModel);

        assertNull("No error should be recorded when the correct model is on top.", handlerCorrectTop.errorMessage);
        assertNull("No warning should be recorded when the correct model is on top.", handlerCorrectTop.warnMessage);
        Mockito.verify(micCorrectTop, Mockito.times(1)).popModel();
    }

    /**
     * A thin subclass of {@link IfModelHandler} that makes {@code addError} and {@code addWarn}
     * visible for the test and records the messages that were supplied.
     */
    private static class TestableIfModelHandler extends IfModelHandler {
        String errorMessage;
        String warnMessage;

        TestableIfModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
        }

        @Override
        public void addWarn(String msg) {
            this.warnMessage = msg;
        }
    }
}
