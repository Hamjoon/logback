package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
     * Verify that {@code DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)} stores the
     * supplied factory method in the processor's internal handler map.
     *
     * <p>The internal map is private, so the test reaches into the class via reflection.
     * The test succeeds if the map contains the expected key/value pair after the call.</p>
     */
    @Test
    public void testAddHandler() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the required constructor arguments.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor under test using the constructor that accepts Context and ModelInterpretationContext.
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Dummy model class – a simple concrete subclass of Model.
        class DummyModel extends NamedComponentModel {
            private static final long serialVersionUID = 1L;
        }

        // Mock the factory method that would create a handler for DummyModel.
        // ModelHandlerFactoryMethod is not generic in this code base, so we mock the raw type.
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        processor.addHandler(DummyModel.class, mockFactory);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Locate the private Map field that holds the handler registrations.
        Field mapField = null;
        for (Field f : DefaultProcessor.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the map should be parameterised with Class and ModelHandlerFactoryMethod.
                // The first Map we encounter is assumed to be the handler map.
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal handler map field in DefaultProcessor", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        // The map must contain the entry we just added.
        assertTrue("Handler map should contain the DummyModel key", handlerMap.containsKey(DummyModel.class));
        assertSame("Handler map should contain the exact factory method instance supplied",
                mockFactory, handlerMap.get(DummyModel.class));
    }
}
