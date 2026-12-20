package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popModel_8_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a fresh interpretation context with a dummy Context and a dummy model
        Context dummyContext = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        Model dummyModel = new Model() {
            // minimal anonymous implementation – no behaviour needed for this test
        };

        // Act: push the model and then pop it
        mic.pushModel(dummyModel);
        Model popped = mic.popModel();

        // Assert: the popped model is the same instance that was pushed
        assertSame("popModel should return the model that was most recently pushed", dummyModel, popped);

        // Assert: the internal stack is now empty – a second pop should raise EmptyStackException
        try {
            mic.popModel();
            fail("Calling popModel on an empty stack should throw EmptyStackException");
        } catch (EmptyStackException expected) {
            // expected path – test passes
        }
    }
}
