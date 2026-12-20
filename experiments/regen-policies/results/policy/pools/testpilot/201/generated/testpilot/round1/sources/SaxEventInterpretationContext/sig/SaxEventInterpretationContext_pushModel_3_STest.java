package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpretationContext_pushModel_3_STest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and the SaxEventInterpretationContext under test
        Context mockContext = mock(Context.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Create a mock Model that also implements PropertyContainer
        Model mockModel = Mockito.mock(Model.class,
                Mockito.withSettings().extraInterfaces(PropertyContainer.class));
        PropertyContainer pc = (PropertyContainer) mockModel;

        // Act: push the model onto the interpretation context
        ic.pushModel(mockModel);

        // Assert 1: the model should be on top of the internal model stack
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<Model> modelStack = (Deque<Model>) stackField.get(ic);
        assertNotNull("modelStack should have been initialised", modelStack);
        assertEquals("The pushed model should be on top of the stack", mockModel, modelStack.peek());

        // Assert 2: because the model implements PropertyContainer, its context must be set
        verify(pc, times(1)).setContext(mockContext);
    }
}
