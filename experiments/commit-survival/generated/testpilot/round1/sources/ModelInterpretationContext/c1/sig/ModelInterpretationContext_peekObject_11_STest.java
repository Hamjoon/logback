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
public class ModelInterpretationContext_peekObject_11_STest {

    @Test
    public void testPeekObject() {
        // Mock the collaborators required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        BeanDescriptionCache beanDescriptionCache = new BeanDescriptionCache();

        // Create the context under test.
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                registry,
                beanDescriptionCache
        );

        // 1. When the stack is empty, peekObject should return null.
        assertNull("peekObject() should return null on an empty stack", mic.peekObject());

        // 2. Push a single object and verify peek returns it without removing.
        String first = "firstObject";
        mic.pushObject(first);
        assertEquals("peekObject() should return the only element on the stack", first, mic.peekObject());

        // 3. Push a second object; peek should now return the most‑recently pushed object.
        Integer second = 42;
        mic.pushObject(second);
        assertEquals("peekObject() should return the top of the stack", second, mic.peekObject());

        // 4. Ensure peek does not modify the stack: pop should still return the same top element.
        Object popped = mic.popObject();
        assertEquals("popObject() should return the element that peekObject() previously observed", second, popped);
        assertEquals("After popping the top, peekObject() should now return the previous element", first, mic.peekObject());

        // 5. Clean up the remaining element and verify the stack is empty again.
        mic.popObject(); // removes 'first'
        assertNull("peekObject() should return null after all elements are removed", mic.peekObject());
    }
}
