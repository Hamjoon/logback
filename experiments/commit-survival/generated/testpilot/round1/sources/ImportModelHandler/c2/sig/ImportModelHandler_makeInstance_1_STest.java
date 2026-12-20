package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // Use reflection to verify that the internal fields were correctly set
        // The fields are declared in the superclass ModelHandlerBase
        Class<?> superClass = handler.getClass().getSuperclass();

        Field contextField = superClass.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied Context instance", mockContext, actualContext);

        Field icField = superClass.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("InterpretationContext field should contain the supplied ModelInterpretationContext instance",
                mockIc, actualIc);
    }
}
