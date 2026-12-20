package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModelHandler_getSupportedModelClass_2_STest {

    /**
     * Minimal concrete subclass that exposes the protected {@code getSupportedModelClass()}
     * method for testing.
     */
    private static class ConcreteDefineModelHandler extends DefineModelHandler {

        // DefineModelHandler requires a Context in its constructor.
        public ConcreteDefineModelHandler() {
            super(new ContextBase());
        }

        // DefineModelHandler declares this abstract method; we provide a no‑op implementation.
        @Override
        public void handleModel(DefineModel model, ActionUtil.Scope scope) {
            // no operation needed for this test
        }

        // Public wrapper to make the protected method accessible from the test.
        public Class<DefineModel> publicGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        ConcreteDefineModelHandler handler = new ConcreteDefineModelHandler();
        Class<?> supportedClass = handler.publicGetSupportedModelClass();

        // The handler must report DefineModel.class as the supported model type.
        assertEquals("DefineModelHandler should support DefineModel class",
                DefineModel.class, supportedClass);
    }
}
