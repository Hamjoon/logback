package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_STest {

    @Test
    public void testPushObject() {
        // Arrange: create a minimal Context and a fresh ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: push a test object onto the interpretation context
        String testObject = "sample-object";
        mic.pushObject(testObject);

        // Assert: the object should be on top of the internal stack
        assertEquals("The object on top of the stack should be the one that was pushed",
                testObject, mic.peekObject());

        // Also verify that the stack size reflects the push operation
        assertEquals("Stack size should be 1 after a single push", 1, mic.getObjectStack().size());
    }
}
