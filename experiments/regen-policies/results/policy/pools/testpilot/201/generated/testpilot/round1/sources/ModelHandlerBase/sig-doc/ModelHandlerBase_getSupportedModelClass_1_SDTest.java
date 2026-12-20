package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_getSupportedModelClass_1_SDTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create an anonymous concrete subclass of the abstract ModelHandlerBase.
        ModelHandlerBase handler = new ModelHandlerBase() {
            @Override
            public void handleModel(Model model) {
                // No‑op implementation for testing purposes.
            }
        };

        // Invoke the method under test.
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // The default implementation should return the generic Model class.
        assertEquals("The default supported model class should be Model.class",
                     Model.class, supportedClass);
    }
}
