package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultProcessor_addHandler_1_STest {

    /**
     * Verify that {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)} stores the
     * supplied factory method in the processor's internal handler map.
     *
     * The test creates a dummy {@link Model} implementation, registers a mock
     * {@link ModelHandlerFactoryMethod} for it and then inspects the private
     * {@code handlerMap} field via reflection to ensure the mapping is present
     * and points to the exact factory instance that was supplied.
     */
    @Test
    public void testAddHandler() throws Exception {
        // Arrange ------------------------------------------------------------
        // mock Context and ModelInterpretationContext – the real implementations are not needed for this test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor requires both Context and ModelInterpretationContext in its constructor
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // a dummy Model subclass
        class DummyModel extends NamedComponentModel {
            private static final long serialVersionUID = 1L;
        }

        // a mock factory method that would normally create a handler for DummyModel
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);

        // Act ----------------------------------------------------------------
        processor.addHandler(DummyModel.class, mockFactory);

        // Assert -------------------------------------------------------------
        // Use reflection to obtain the private handler map
        Field mapField = DefaultProcessor.class.getDeclaredField("handlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        // The map must contain exactly one entry for DummyModel
        assertNotNull("handlerMap should not be null", handlerMap);
        assertTrue("handlerMap should contain the DummyModel key", handlerMap.containsKey(DummyModel.class));
        assertSame("The stored factory must be the same instance that was added",
                mockFactory, handlerMap.get(DummyModel.class));
    }
}
