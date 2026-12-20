package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_SBTest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real factory instance and inject the required
        // fields (context) via reflection.
        // -----------------------------------------------------------------
        // mock the Context – the processor does not use it directly in this test
        Context mockContext = Mockito.mock(Context.class);

        // mock the parent ModelInterpretationContext – required by the constructor
        ModelInterpretationContext mockParentMic = Mockito.mock(ModelInterpretationContext.class);

        // mock a generic Model – also required by the constructor
        Model mockModel = Mockito.mock(Model.class);

        // instantiate the factory using the proper constructor
        AppenderFactoryUsingSiftModel factory =
                new AppenderFactoryUsingSiftModel(mockParentMic, mockModel, "anyValue");

        // inject the private 'context' field (the constructor does not set it)
        Field ctxField = AppenderFactoryUsingSiftModel.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        SiftProcessor<Appender<?>> processor = factory.getSiftingModelProcessor("anyValue");

        // -----------------------------------------------------------------
        // Assert – basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("Processor must not be null", processor);
        assertThat("Processor must be a SiftProcessor", processor, instanceOf(SiftProcessor.class));

        // -----------------------------------------------------------------
        // Assert – the processor must contain handlers for the expected model types.
        // The handler map lives in the superclass ModelProcessor.
        // -----------------------------------------------------------------
        Field handlerMapField = processor.getClass()
                                          .getSuperclass()          // ModelProcessor
                                          .getDeclaredField("handlerMap");
        handlerMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ?> handlerMap =
                (Map<Class<? extends Model>, ?>) handlerMapField.get(processor);

        assertThat("Handler map must contain a handler for ParamModel",
                handlerMap.keySet(), hasItem(ParamModel.class));
        assertThat("Handler map must contain a handler for PropertyModel",
                handlerMap.keySet(), hasItem(PropertyModel.class));
        assertThat("Handler map must contain a handler for ImplicitModel",
                handlerMap.keySet(), hasItem(ImplicitModel.class));
        assertThat("Handler map must contain a handler for AppenderModel",
                handlerMap.keySet(), hasItem(AppenderModel.class));
        assertThat("Handler map must contain a handler for SiftModel",
                handlerMap.keySet(), hasItem(SiftModel.class));
    }
}
