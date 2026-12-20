package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_STest {

    @Test
    public void testGetTopModel() {
        // Arrange: create a minimal Logback context and the interpretation context under test
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the stack is empty – peekObject (the underlying stack) should return null
        assertNull("Top model should be null when the stack is empty", mic.peekObject());

        // Push first model and verify it becomes the top model (via peekObject)
        Model modelA = Mockito.mock(Model.class);
        mic.pushModel(modelA);
        assertSame("Top model should be the model that was just pushed", modelA, mic.peekObject());

        // Push a second model – it should now be the top model
        Model modelB = Mockito.mock(Model.class);
        mic.pushModel(modelB);
        assertSame("Top model should be the most recently pushed model", modelB, mic.peekObject());

        // Pop the top model and verify the returned value and the new top model
        Model popped = mic.popModel();
        assertSame("Popped model should be the most recent one", modelB, popped);
        assertSame("After popping, the previous model should become the top", modelA, mic.peekObject());

        // Pop the remaining model – the stack becomes empty again
        mic.popModel();
        assertNull("Top model should be null after all models are popped", mic.peekObject());
    }
}
