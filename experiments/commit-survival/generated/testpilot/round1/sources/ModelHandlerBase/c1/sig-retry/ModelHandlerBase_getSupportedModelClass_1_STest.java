package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_STest {

    /**
     * Minimal {@link Model} implementation used only for the generic type argument.
     * {@link Model} is a class (not an interface), so we extend it.
     */
    public static class DummyModel extends Model {
        // No additional behavior required for this test.
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} that simply exposes the
     * protected {@code getSupportedModelClass()} method via a public wrapper.
     * {@code ModelHandlerBase} is not generic, therefore we do not supply any type
     * arguments.
     */
    public static class DummyModelHandler extends ModelHandlerBase {

        public DummyModelHandler() {
            super();
        }

        /** Exposes the protected method for testing purposes. */
        public Class<? extends Model> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        DummyModelHandler handler = new DummyModelHandler();

        // Use the public wrapper to obtain the supported model class.
        Class<? extends Model> supportedClass = handler.getSupportedModelClassPublic();

        // Verify that the returned class is exactly DummyModel.class.
        assertEquals("The supported model class should be DummyModel",
                     DummyModel.class, supportedClass);
    }
}
