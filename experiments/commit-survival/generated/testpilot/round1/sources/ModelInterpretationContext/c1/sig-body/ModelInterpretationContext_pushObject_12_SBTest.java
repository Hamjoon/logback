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
 * Tests for {@link ModelInterpretationContext#pushObject(Object)}.
 */
public class ModelInterpretationContext_pushObject_12_SBTest {

    @Test
    public void testPushObject() {
        // ----- Arrange -------------------------------------------------------
        // Mock all required collaborators for the ModelInterpretationContext ctor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Create the context under test.
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanCache,
                mockRegistry
        );

        // Ensure the stack is initially empty.
        assertEquals("Stack should be empty before any push", 0, mic.getObjectStackSize());

        // ----- Act -----------------------------------------------------------
        String firstObject = "first";
        mic.pushObject(firstObject);

        // ----- Assert --------------------------------------------------------
        // After first push the size must be 1 and the top element must be the object we pushed.
        assertEquals("Stack size after first push", 1, mic.getObjectStackSize());
        assertSame("Top of stack should be the first object", firstObject, mic.peekObject());

        // Push a second object and verify stack behaviour.
        Integer secondObject = 42;
        mic.pushObject(secondObject);

        assertEquals("Stack size after second push", 2, mic.getObjectStackSize());
        assertSame("Top of stack should now be the second object", secondObject, mic.peekObject());

        // Pop and verify that the first object is now on top.
        Object popped = mic.popObject();
        assertSame("Popped object should be the second object", secondObject, popped);
        assertEquals("Stack size after pop", 1, mic.getObjectStackSize());
        assertSame("Top of stack should be the first object after pop", firstObject, mic.peekObject());
    }
}
