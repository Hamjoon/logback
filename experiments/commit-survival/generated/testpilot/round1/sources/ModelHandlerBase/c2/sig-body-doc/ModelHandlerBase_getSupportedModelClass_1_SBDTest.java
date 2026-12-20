package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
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
    public static class DummyModel implements Model {
        // No behaviour needed for this test.
    }

    /**
     * A {@link ModelHandlerBase} subclass that overrides {@code getSupportedModelClass}
     * to return {@link DummyModel}.
     */
    public static class DummyHandler extends ModelHandlerBase {

        public DummyHandler(Context context) {
            // ModelHandlerBase extends ContextAwareBase, which provides setContext().
            setContext(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return DummyModel.class;
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // --------------------------------------------------------------------
        // 1. Verify the default implementation (no override) returns Model.class
        // --------------------------------------------------------------------
        ModelHandlerBase defaultHandler = new ModelHandlerBase() {
            // No override – use the base implementation.
        };
        // The base class expects a Context; provide a mock to avoid NPEs.
        defaultHandler.setContext(Mockito.mock(Context.class));

        Class<? extends Model> defaultSupported = defaultHandler.getSupportedModelClass();
        assertThat("Default handler should support the generic Model class",
                defaultSupported, is(Model.class));

        // --------------------------------------------------------------------
        // 2. Verify a subclass that overrides the method returns its own class
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        DummyHandler customHandler = new DummyHandler(mockContext);

        Class<? extends Model> customSupported = customHandler.getSupportedModelClass();
        assertThat("Custom handler should report DummyModel as the supported class",
                customSupported, is(DummyModel.class));
    }
}
