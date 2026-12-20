package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_STest {

    @Test
    public void testPushObject() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: push first object and verify stack state
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("Top of stack should be the object just pushed", first, mic.peekObject());

        List<Object> stackAfterFirstPush = mic.getObjectStack();
        assertNotNull("Object stack must not be null", stackAfterFirstPush);
        assertEquals("Stack size should be 1 after first push", 1, stackAfterFirstPush.size());
        assertEquals("The only element in the stack should be the first object", first, stackAfterFirstPush.get(0));

        // Act & Assert: push second object and verify that it becomes the new top while the first remains underneath
        Integer second = 12345;
        mic.pushObject(second);
        assertEquals("Top of stack should now be the second object", second, mic.peekObject());

        List<Object> stackAfterSecondPush = mic.getObjectStack();
        assertEquals("Stack size should be 2 after second push", 2, stackAfterSecondPush.size());
        assertEquals("First element should still be the first object", first, stackAfterSecondPush.get(0));
        assertEquals("Second element should be the second object", second, stackAfterSecondPush.get(1));
    }
}
