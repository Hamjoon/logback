package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#pushObject(Object)}.
 *
 * The original test used a constructor and methods that are not present in the
 * current {@code ModelInterpretationContext} API.  This version adapts the test
 * to the real API:
 * <ul>
 *   <li>Only the {@code Context}‑only constructor is used.</li>
 *   <li>Stack size is obtained via {@code getObjectStack().size()}.</li>
 * </ul>
 */
public class ModelInterpretationContext_pushObject_12_SBTest {

    @Test
    public void testPushObject() {
        // ----- Arrange -------------------------------------------------------
        // Mock the required Context collaborator.
        Context mockContext = Mockito.mock(Context.class);

        // Create the context under test using the public constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Ensure the stack is initially empty.
        assertEquals("Stack should be empty before any push",
                0, mic.getObjectStack().size());

        // ----- Act -----------------------------------------------------------
        String firstObject = "first";
        mic.pushObject(firstObject);

        // ----- Assert --------------------------------------------------------
        // After first push the size must be 1 and the top element must be the object we pushed.
        assertEquals("Stack size after first push",
                1, mic.getObjectStack().size());
        assertSame("Top of stack should be the first object",
                firstObject, mic.peekObject());

        // Push a second object and verify stack behaviour.
        Integer secondObject = 42;
        mic.pushObject(secondObject);

        assertEquals("Stack size after second push",
                2, mic.getObjectStack().size());
        assertSame("Top of stack should now be the second object",
                secondObject, mic.peekObject());

        // Pop and verify that the first object is now on top.
        Object popped = mic.popObject();
        assertSame("Popped object should be the second object",
                secondObject, popped);
        assertEquals("Stack size after pop",
                1, mic.getObjectStack().size());
        assertSame("Top of stack should be the first object after pop",
                firstObject, mic.peekObject());
    }
}
