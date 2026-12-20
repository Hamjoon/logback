package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelHandlerBase#getSupportedModelClass()}.
 */
public class ModelHandlerBase_getSupportedModelClass_1_SBDTest {

    /**
     * A minimal {@link Model} implementation used for testing a custom
     * {@link ModelHandlerBase} subclass.
     */
    public static class DummyModel extends Model {
        // No additional behaviour required for this test.
    }

    /**
     * A {@link ModelHandlerBase} subclass that overrides {@code getSupportedModelClass}
     * to return {@link DummyModel}.
     */
    public static class DummyHandler extends ModelHandlerBase {

        public DummyHandler(Context context) {
            // ModelHandlerBase has a constructor that requires a Context.
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return DummyModel.class;
        }

        @Override
        protected void handle(ModelInterpretationContext mic, Model model) {
            // No processing needed for this test.
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // --------------------------------------------------------------------
        // 1. Verify the default implementation (no override) returns Model.class
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelHandlerBase defaultHandler = new ModelHandlerBase(mockContext) {
            @Override
            protected void handle(ModelInterpretationContext mic, Model model) {
                // No processing needed for this test.
            }
        };

        Class<? extends Model> defaultSupported = defaultHandler.getSupportedModelClass();
        assertThat("Default handler should support the generic Model class",
                defaultSupported, is(Model.class));

        // --------------------------------------------------------------------
        // 2. Verify a subclass that overrides the method returns its own class
        // --------------------------------------------------------------------
        DummyHandler customHandler = new DummyHandler(mockContext);

        Class<? extends Model> customSupported = customHandler.getSupportedModelClass();
        assertThat("Custom handler should report DummyModel as the supported class",
                customSupported, is(DummyModel.class));
    }
}
