package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ModelClassToModelHandlerLinkerBase_sealModelFilters_2_STest {

    /**
     * A minimal concrete subclass of {@link ModelClassToModelHandlerLinkerBase}
     * that forwards the required {@link Context} to the superclass constructor.
     */
    private static class ConcreteLinker extends ModelClassToModelHandlerLinkerBase {
        ConcreteLinker(Context context) {
            super(context);
        }
        // No additional behaviour required for the test.
    }

    @Test
    public void testSealModelFilters() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the objects required for the test
        // -----------------------------------------------------------------
        // Mock a Context – DefaultProcessor needs a Context but does not use it
        // for the behaviour we are testing.
        Context mockContext = Mockito.mock(Context.class);

        // Mock a ModelInterpretationContext – required by DefaultProcessor's ctor.
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create a fresh DefaultProcessor instance.
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Create an instance of the concrete linker, passing the mocked Context.
        ConcreteLinker linker = new ConcreteLinker(mockContext);

        // -----------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // -----------------------------------------------------------------
        Method sealMethod = ModelClassToModelHandlerLinkerBase.class
                .getDeclaredMethod("sealModelFilters", DefaultProcessor.class);
        sealMethod.setAccessible(true);
        sealMethod.invoke(linker, processor);

        // -----------------------------------------------------------------
        // Assert – verify that the expected model‑handler bindings are present.
        // -----------------------------------------------------------------
        // The DefaultProcessor exposes a public getModelHandler(Class<?>) method.
        Method getHandlerMethod = DefaultProcessor.class.getMethod("getModelHandler", Class.class);

        // 1. DefineModel should be linked to DefineModelHandler
        Object defineHandler = getHandlerMethod.invoke(processor, DefineModel.class);
        assertNotNull("DefineModel should have a handler after sealing", defineHandler);
        assertTrue("Handler for DefineModel must be an instance of DefineModelHandler",
                defineHandler instanceof DefineModelHandler);

        // 2. EventEvaluatorModel should be linked to EventEvaluatorModelHandler
        Object evaluatorHandler = getHandlerMethod.invoke(processor, EventEvaluatorModel.class);
        assertNotNull("EventEvaluatorModel should have a handler after sealing", evaluatorHandler);
        assertTrue("Handler for EventEvaluatorModel must be an instance of EventEvaluatorModelHandler",
                evaluatorHandler instanceof EventEvaluatorModelHandler);
    }
}
