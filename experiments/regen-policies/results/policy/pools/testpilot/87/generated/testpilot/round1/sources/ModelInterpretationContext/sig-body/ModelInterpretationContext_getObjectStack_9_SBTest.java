package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import org.junit.Test;
import java.util.Stack;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getObjectStack_9_SBTest {

    @Test
    public void testGetObjectStack() {
        // Mock the configurator required by the ModelInterpretationContext constructor
        JoranConfiguratorBase configurator = org.mockito.Mockito.mock(JoranConfiguratorBase.class);

        // Create the context under test
        ModelInterpretationContext mic = new ModelInterpretationContext(configurator);

        // Verify that the object stack is non‑null and initially empty
        Stack<Object> stack1 = mic.getObjectStack();
        assertNotNull("Object stack should not be null", stack1);
        assertTrue("Object stack should be empty initially", stack1.isEmpty());

        // Verify that repeated calls return the same Stack instance
        Stack<Object> stack2 = mic.getObjectStack();
        assertSame("Subsequent calls should return the same Stack instance", stack1, stack2);

        // Manipulate the stack and ensure the changes are reflected
        stack1.push("test-element");
        assertEquals("Stack size should be 1 after push", 1, stack1.size());
        assertEquals("Top element should be the one that was pushed", "test-element", stack1.peek());

        // Ensure the second reference sees the same state
        assertEquals("Second reference should see the same size", 1, stack2.size());
        assertEquals("Second reference should see the same top element", "test-element", stack2.peek());
    }
}
