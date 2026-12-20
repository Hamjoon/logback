package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests {@link AppenderFactoryUsingSiftModel#getSiftingModelProcessor(String)}.
 */
public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_SBTest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a factory with a mocked Context and the required
        // constructor arguments (ModelInterpretationContext, Model, String).
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model dummyModel = Mockito.mock(Model.class); // the concrete type is irrelevant for this test
        String dummyName = "anyValue";

        // The constructor of AppenderFactoryUsingSiftModel requires the three arguments above.
        AppenderFactoryUsingSiftModel factory =
                new AppenderFactoryUsingSiftModel(mic, dummyModel, dummyName);

        // The factory has a protected field named "context".  Use reflection to inject the mock.
        try {
            Field ctxField = AppenderFactoryUsingSiftModel.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(factory, mockContext);
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes and the field is not present, the test will still
            // exercise the method – the method itself does not depend on the field for this
            // particular test scenario.
        }

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        SiftProcessor<?> siftProcessor = factory.getSiftingModelProcessor("anyValue");

        // -----------------------------------------------------------------
        // Assert – the processor must not be null and must contain the expected handlers.
        // -----------------------------------------------------------------
        assertNotNull("The returned SiftProcessor must not be null", siftProcessor);

        // The SiftProcessor stores its handlers in a private map.  The exact field name
        // may vary between Logback versions, so we try the known possibilities.
        Field handlersField;
        try {
            handlersField = siftProcessor.getClass().getDeclaredField("handlerMap");
        } catch (NoSuchFieldException e) {
            // Fallback to the name used in older versions.
            handlersField = siftProcessor.getClass().getDeclaredField("handlers");
        }
        handlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ?> handlers =
                (Map<Class<? extends Model>, ?>) handlersField.get(siftProcessor);

        // Verify that the expected model classes have been registered.
        assertThat("Handler map should contain ParamModel", handlers.keySet(),
                Matchers.hasItem(ParamModel.class));
        assertThat("Handler map should contain PropertyModel", handlers.keySet(),
                Matchers.hasItem(PropertyModel.class));
        assertThat("Handler map should contain ImplicitModel", handlers.keySet(),
                Matchers.hasItem(ImplicitModel.class));
        assertThat("Handler map should contain AppenderModel", handlers.keySet(),
                Matchers.hasItem(AppenderModel.class));
        assertThat("Handler map should contain SiftModel", handlers.keySet(),
                Matchers.hasItem(SiftModel.class));
    }
}
