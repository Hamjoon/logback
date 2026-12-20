package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.Matchers.hasItems;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}.
 */
public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_SBTest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // Arrange – create a factory and inject the required collaborators via reflection
        // Mock parent ModelInterpretationContext – needed for construction
        ModelInterpretationContext mockParentMic = Mockito.mock(ModelInterpretationContext.class);
        // Mock Model – required by the constructor (the concrete type is irrelevant for this test)
        Model mockModel = Mockito.mock(Model.class);
        // Create the factory using the constructor that the class actually provides
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel(mockParentMic, mockModel, "anyValue");

        // Mock Context – the processor only stores it, no behaviour is required for this test
        Context mockContext = Mockito.mock(Context.class);
        // Use reflection to set the private field 'context' (the constructor does not initialise it)
        setPrivateField(factory, "context", mockContext);

        // Act – obtain the sift processor
        SiftProcessor<?> processor = factory.getSiftingModelProcessor("anyValue");

        // Assert – processor is not null
        assertNotNull("The returned SiftProcessor must not be null", processor);

        // The processor registers handlers for several model types.
        // These handlers are stored in a private map called 'handlerMap'.
        // We inspect that map via reflection.
        Field handlerMapField = processor.getClass().getDeclaredField("handlerMap");
        handlerMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ?> handlerMap = (Map<Class<?>, ?>) handlerMapField.get(processor);

        // Verify that the expected model classes have been registered
        assertThat(
                "Handler map should contain handlers for the required model classes",
                handlerMap.keySet(),
                hasItems(
                        ParamModel.class,
                        PropertyModel.class,
                        ImplicitModel.class,
                        AppenderModel.class,
                        SiftModel.class
                )
        );
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
