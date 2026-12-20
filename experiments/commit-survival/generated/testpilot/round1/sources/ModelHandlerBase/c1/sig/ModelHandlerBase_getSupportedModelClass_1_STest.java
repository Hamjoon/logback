package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_STest {

    // A minimal Model implementation used only for the generic type argument.
    public static class DummyModel implements Model {
        // No additional behavior required for this test.
    }

    // Concrete subclass of ModelHandlerBase that binds the generic type to DummyModel.
    public static class DummyModelHandler extends ModelHandlerBase<DummyModel> {
        // No‑arg constructor – the superclass has a no‑arg constructor in Logback.
        public DummyModelHandler() {
            super();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        DummyModelHandler handler = new DummyModelHandler();

        // The protected method is accessible from the subclass instance.
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly DummyModel.class.
        assertEquals("The supported model class should be DummyModel", DummyModel.class, supportedClass);
    }
}
