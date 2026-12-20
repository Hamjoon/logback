package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ModelHandlerBase#getSupportedModelClass()}.
 */
public class ModelHandlerBase_getSupportedModelClass_1_SDTest {

    /**
     * Dummy {@link Model} implementation used for a custom handler.
     */
    public static class DummyModel extends Model {
        // No behaviour needed for this test.
    }

    /**
     * A concrete handler that does **not** override {@code getSupportedModelClass()}.
     * It therefore should inherit the default implementation.
     */
    public static class DefaultHandler extends ModelHandlerBase {
        /** Exposes the protected method for testing. */
        public Class<? extends Model> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        /** Minimal implementation of the abstract {@code handle} method. */
        @Override
        protected void handle(ModelInterpretationContext context, Model model) {
            // No‑op for the purpose of this test.
        }
    }

    /**
     * A concrete handler that overrides {@code getSupportedModelClass()} to return
     * {@link DummyModel}.
     */
    public static class CustomHandler extends ModelHandlerBase {
        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return DummyModel.class;
        }

        /** Exposes the protected method for testing. */
        public Class<? extends Model> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        /** Minimal implementation of the abstract {@code handle} method. */
        @Override
        protected void handle(ModelInterpretationContext context, Model model) {
            // No‑op for the purpose of this test.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Default handler – should return the generic Model class.
        DefaultHandler defaultHandler = new DefaultHandler();
        Class<? extends Model> defaultResult = defaultHandler.exposeSupportedModelClass();
        assertNotNull("Default handler should not return null", defaultResult);
        // The default implementation in Logback returns Model.class.
        assertThat(defaultResult, is(Model.class));

        // Custom handler – should return the class we specified.
        CustomHandler customHandler = new CustomHandler();
        Class<? extends Model> customResult = customHandler.exposeSupportedModelClass();
        assertNotNull("Custom handler should not return null", customResult);
        assertThat(customResult, is(DummyModel.class));
    }
}
