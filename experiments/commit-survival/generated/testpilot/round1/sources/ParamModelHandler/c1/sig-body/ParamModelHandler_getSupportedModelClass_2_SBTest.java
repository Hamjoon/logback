package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * A minimal concrete subclass of {@link ParamModelHandler} that exposes the
     * protected {@code getSupportedModelClass()} method for testing.
     */
    private static class TestParamModelHandler extends ParamModelHandler {
        @Override
        public void handle(Model model, ModelInterpretationContext context) throws ModelHandlerException {
            // No‑op implementation – not needed for this test.
        }

        /** Exposes the protected method. */
        public Class<ParamModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestParamModelHandler handler = new TestParamModelHandler();
        Class<ParamModel> supportedClass = handler.exposeSupportedModelClass();

        // The handler must report ParamModel.class as the supported model type.
        assertEquals("ParamModelHandler should support ParamModel.class", ParamModel.class, supportedClass);
    }
}
