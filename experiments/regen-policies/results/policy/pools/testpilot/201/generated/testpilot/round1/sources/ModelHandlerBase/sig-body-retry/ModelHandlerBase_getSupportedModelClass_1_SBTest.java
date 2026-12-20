package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Provide a concrete Context required by the ModelHandlerBase constructor
        Context context = new ContextBase();

        // Create a minimal concrete subclass of the abstract ModelHandlerBase
        ModelHandlerBase handler = new ModelHandlerBase(context) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // No‑op implementation for testing purposes
            }
        };

        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // The default implementation should return Model.class
        assertEquals("The supported model class should be Model.class",
                     Model.class, supportedClass);
    }
}
