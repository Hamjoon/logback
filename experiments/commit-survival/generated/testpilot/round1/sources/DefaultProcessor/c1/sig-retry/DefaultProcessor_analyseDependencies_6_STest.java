package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests the {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The method is {@code protected}, therefore we expose it via an anonymous subclass.
 */
public class DefaultProcessor_analyseDependencies_6_STest {

    /**
     * Simple concrete {@link Model} implementation that allows us to control the
     * {@link ModelHandlerFactoryMethod} returned by {@code getModelHandlerFactoryMethod()}.
     */
    private static class SimpleModel extends Model {
        private final ModelHandlerFactoryMethod factoryMethod;

        SimpleModel(ModelHandlerFactoryMethod factoryMethod) {
            this.factoryMethod = factoryMethod;
        }

        @Override
        public ModelHandlerFactoryMethod getModelHandlerFactoryMethod() {
            return factoryMethod;
        }
    }

    @Test
    public void testAnalyseDependencies() {
        // --------------------------------------------------------------------
        // 1. Prepare the processor – its constructor requires a Context and a
        //    ModelInterpretationContext.  Both are supplied as Mockito mocks.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic) {
            /** Expose the protected method for the test. */
            public void exposeAnalyseDependencies(Model model) {
                analyseDependencies(model);
            }
        };

        // --------------------------------------------------------------------
        // 2. Model with a null ModelHandlerFactoryMethod – the method should
        //    simply return without throwing any exception.
        // --------------------------------------------------------------------
        Model modelWithNullFactory = new SimpleModel(null);
        try {
            processor.exposeAnalyseDependencies(modelWithNullFactory);
        } catch (Exception e) {
            fail("analyseDependencies threw an exception when the factory method was null: " + e);
        }

        // --------------------------------------------------------------------
        // 3. Model with a non‑null (mocked) ModelHandlerFactoryMethod – the method
        //    should still complete without throwing.  No side‑effects are asserted
        //    because the contract of analyseDependencies is internal.
        // --------------------------------------------------------------------
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);
        Model modelWithFactory = new SimpleModel(mockFactory);
        try {
            processor.exposeAnalyseDependencies(modelWithFactory);
        } catch (Exception e) {
            fail("analyseDependencies threw an exception with a non‑null factory method: " + e);
        }
    }
}
