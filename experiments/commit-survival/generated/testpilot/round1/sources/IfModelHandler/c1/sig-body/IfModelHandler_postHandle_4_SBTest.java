package ch.qos.logback.core.model.processor.conditional;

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
        TestableIfModelHandler handlerEmpty = new TestableIfModelHandler();

        handlerEmpty.postHandle(micEmpty, ifModel);

        assertEquals("Unexpected unexpected empty model stack.", handlerEmpty.errorMessage);
        assertNull(handlerEmpty.warnMessage);

        // -----------------------------------------------------------------
        // 2. mic.isModelStackEmpty() == false, peekModel() returns a different object → addWarn is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micWrongTop = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micWrongTop.isModelStackEmpty()).thenReturn(false);
        Object otherObject = new Object();
        Mockito.when(micWrongTop.peekModel()).thenReturn(otherObject);
        TestableIfModelHandler handlerWrongTop = new TestableIfModelHandler();

        handlerWrongTop.postHandle(micWrongTop, ifModel);

        assertNull(handlerWrongTop.errorMessage);
        assertThat(handlerWrongTop.warnMessage,
                Matchers.containsString(
                        "The object [" + otherObject + "] on the top the of the stack is not the expected [" + ifModel));

        // -----------------------------------------------------------------
        // 3. mic.isModelStackEmpty() == false, peekModel() returns the same IfModel → popModel() is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micCorrectTop = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(micCorrectTop.isModelStackEmpty()).thenReturn(false);
        Mockito.when(micCorrectTop.peekModel()).thenReturn(ifModel);
        TestableIfModelHandler handlerCorrectTop = new TestableIfModelHandler();

        handlerCorrectTop.postHandle(micCorrectTop, ifModel);

        assertNull(handlerCorrectTop.errorMessage);
        assertNull(handlerCorrectTop.warnMessage);
        Mockito.verify(micCorrectTop, Mockito.times(1)).popModel();
    }

    /**
     * A thin subclass of {@link IfModelHandler} that makes {@code addError} and {@code addWarn}
     * visible for the test and records the messages that were supplied.
     */
    private static class TestableIfModelHandler extends IfModelHandler {
        String errorMessage;
        String warnMessage;

        @Override
        protected void addError(String msg) {
            this.errorMessage = msg;
        }

        @Override
        protected void addWarn(String msg) {
            this.warnMessage = msg;
        }
    }
}
