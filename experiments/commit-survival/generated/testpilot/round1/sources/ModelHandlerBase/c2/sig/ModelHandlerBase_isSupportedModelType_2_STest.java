package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_STest {

    // Simple stub implementations of the Model interface for testing.
    static class DummyModel implements Model { }
    static class OtherModel implements Model { }

    @Test
    public void testIsSupportedModelType() {
        // Create a concrete handler that declares DummyModel as the supported type.
        ModelHandlerBase handler = new ModelHandlerBase() {
            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return DummyModel.class;
            }

            @Override
            public void handle(Model model) {
                // No‑op: not needed for this test.
            }
        };

        Model dummy = new DummyModel();
        Model other = new OtherModel();

        // Verify that the handler recognises the supported model type.
        assertTrue("DummyModel should be supported", handler.isSupportedModelType(dummy));

        // Verify that a different model type is not supported.
        assertFalse("OtherModel should not be supported", handler.isSupportedModelType(other));
    }
}
