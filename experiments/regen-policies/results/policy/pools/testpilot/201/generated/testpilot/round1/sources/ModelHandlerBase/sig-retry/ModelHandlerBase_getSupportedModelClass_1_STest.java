package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

// Test class for ModelHandlerBase#getSupportedModelClass()
public class ModelHandlerBase_getSupportedModelClass_1_STest {

    // A simple Model implementation used for the test
    static class DummyModel extends Model {
        // No additional behaviour required for the test
    }

    // Concrete handler extending the (non‑generic) ModelHandlerBase
    static class DummyHandler extends ModelHandlerBase {

        // No‑arg constructor – ModelHandlerBase does not require a Context in its default form
        public DummyHandler() {
            super();
        }

        // Minimal implementation of the abstract method declared in ModelHandlerBase
        @Override
        public void handleModel(Model model) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Instantiate the concrete handler
        DummyHandler handler = new DummyHandler();

        // Invoke the protected method (accessible because the test resides in the same package)
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class matches the expected DummyModel class
        assertEquals(DummyModel.class, supportedClass);
    }
}
