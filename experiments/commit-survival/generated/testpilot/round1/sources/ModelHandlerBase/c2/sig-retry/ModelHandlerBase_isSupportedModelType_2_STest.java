package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBase_isSupportedModelType_2_STest {

    /** Simple concrete subclasses of {@link Model} used only for type‑checking. */
    static class DummyModel extends Model { }

    static class OtherModel extends Model { }

    @Test
    public void testIsSupportedModelType() {
        // ModelHandlerBase requires a Context instance.
        Context context = new ContextBase();

        // Create a concrete handler that declares DummyModel as the supported type.
        ModelHandlerBase handler = new ModelHandlerBase(context) {
            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return DummyModel.class;
            }

            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // No‑op – not needed for this test.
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
