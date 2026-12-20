package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * A minimal concrete subclass of {@link ParamModelHandler} that exposes the
     * protected {@code getSupportedModelClass()} method for testing.
     *
     * The superclass {@code ParamModelHandler} requires a {@link Context} and a
     * {@link BeanDescriptionCache} in its constructor. For the purpose of this
     * test those dependencies are not used, so we can safely pass {@code null}
     * values.
     */
    private static class TestParamModelHandler extends ParamModelHandler {

        /** Constructor that satisfies the superclass requirements. */
        TestParamModelHandler() {
            super(null, null); // dependencies are irrelevant for this test
        }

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
        assertEquals("ParamModelHandler should support ParamModel.class",
                     ParamModel.class, supportedClass);
    }
}
