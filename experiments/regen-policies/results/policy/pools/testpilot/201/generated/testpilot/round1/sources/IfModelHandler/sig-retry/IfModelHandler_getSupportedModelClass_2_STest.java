package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link IfModelHandler}.
 * The method is accessed via a small test‑specific subclass that exposes it as a public method.
 */
public class IfModelHandler_getSupportedModelClass_2_STest {

    /**
     * Simple subclass that makes the protected method visible for testing.
     */
    private static class TestableIfModelHandler extends IfModelHandler {

        /**
         * Creates the handler with a dummy {@link Context} required by the superclass constructor.
         */
        TestableIfModelHandler() {
            super(new ContextBase());
        }

        /**
         * Exposes the protected {@code getSupportedModelClass()} method.
         *
         * @return the {@link Class} object that {@code IfModelHandler} supports.
         */
        public Class<IfModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        // The {@code handle} method is not needed for this test, but we must provide a concrete
        // implementation because {@code IfModelHandler} is not abstract. Delegating to the super
        // implementation keeps the behaviour unchanged.
        @Override
        public void handle(ModelInterpretationContext context, IfModel model) throws ModelHandlerException {
            super.handle(context, model);
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableIfModelHandler handler = new TestableIfModelHandler();
        Class<?> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler should report that it supports the {@code IfModel} class.
        assertEquals("IfModelHandler should support IfModel.class", IfModel.class, supportedClass);
    }
}
