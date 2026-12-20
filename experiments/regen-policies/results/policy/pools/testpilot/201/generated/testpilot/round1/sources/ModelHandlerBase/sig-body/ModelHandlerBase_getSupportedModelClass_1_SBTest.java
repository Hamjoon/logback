package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create a minimal concrete subclass of the abstract ModelHandlerBase
        ModelHandlerBase handler = new ModelHandlerBase() {
            @Override
            public void handle(Model model) {
                // No‑op implementation for testing purposes
            }
        };

        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // The default implementation should return Model.class
        assertEquals("The supported model class should be Model.class", Model.class, supportedClass);
    }
}
