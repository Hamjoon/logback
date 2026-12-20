package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SaxEventInterpretationContext#pushModel(Model)}.
 */
public class SaxEventInterpretationContext_pushModel_3_STest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context, a mock Model and a mock SaxEventInterpreter
        Context mockContext = mock(Context.class);
        Model mockModel = mock(Model.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);

        // SaxEventInterpretationContext has a constructor that accepts a Context and a SaxEventInterpreter
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: push the model
        ctx.pushModel(mockModel);

        // Assert 1: the internal model stack must contain the model.
        // The field is private; use reflection to obtain it.
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(ctx);

        assertNotNull("modelStack should not be null", modelStack);
        assertEquals("modelStack should contain exactly one element", 1, modelStack.size());
        assertSame("The element on the stack should be the model we pushed", mockModel, modelStack.peek());
    }
}
