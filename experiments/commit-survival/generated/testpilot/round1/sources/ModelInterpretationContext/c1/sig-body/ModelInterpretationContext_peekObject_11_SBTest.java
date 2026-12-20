package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekObject()}.
 */
public class ModelInterpretationContext_peekObject_11_SBTest {

    @Test
    public void testPeekObject() {
        // Arrange – create a context with the minimal required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The constructor used by Logback for ModelInterpretationContext takes a Context and a Model.
        // If the signature changes, adjust the instantiation accordingly.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act & Assert – push a first object and verify peek returns it
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("peekObject should return the object that was just pushed",
                first, mic.peekObject());

        // Push a second object and verify peek now returns the new top of the stack
        Integer second = 123;
        mic.pushObject(second);
        assertEquals("peekObject should return the most recently pushed object",
                second, mic.peekObject());

        // Pop the top object and verify the stack is restored to the previous element
        Object popped = mic.popObject();
        assertEquals("popObject should return the most recent object", second, popped);
        assertEquals("After popping, peekObject should return the previous object",
                first, mic.peekObject());

        // Finally, pop the remaining object and ensure peekObject now returns null (empty stack)
        mic.popObject(); // removes 'first'
        assertNull("peekObject should return null when the stack is empty", mic.peekObject());
    }
}
