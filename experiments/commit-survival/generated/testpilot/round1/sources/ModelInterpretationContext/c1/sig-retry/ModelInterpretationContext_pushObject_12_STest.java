package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_STest {

    @Test
    public void testPushObject() {
        // Arrange – create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        // Use the constructor that accepts a Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // The object stack must be empty before any push
        assertTrue("Object stack should be empty initially", mic.getObjectStack().isEmpty());

        // Act – push the first object
        String first = "firstObject";
        mic.pushObject(first);

        // Assert – the stack now contains exactly one element and peek returns the pushed object
        assertEquals("Stack size should be 1 after first push", 1, mic.getObjectStack().size());
        assertSame("peekObject should return the first pushed object", first, mic.peekObject());

        // Act – push a second object
        Integer second = 42;
        mic.pushObject(second);

        // Assert – the stack size increased and peek now returns the second object
        assertEquals("Stack size should be 2 after second push", 2, mic.getObjectStack().size());
        assertSame("peekObject should return the most recently pushed object", second, mic.peekObject());
    }
}
