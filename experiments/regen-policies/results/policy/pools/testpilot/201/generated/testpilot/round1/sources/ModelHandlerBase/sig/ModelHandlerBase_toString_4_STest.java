package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.model.processor.ModelHandlerBase
// public String toString()
public class ModelHandlerBase_toString_4_STest {

    /**
     * A minimal {@link Model} implementation used only for the purpose of this test.
     */
    private static class DummyModel implements Model {
        @Override
        public String toString() {
            return "DummyModel";
        }
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} that simply forwards the model
     * to the superclass constructor. All abstract methods are given empty bodies
     * because they are irrelevant for the {@code toString()} test.
     */
    private static class TestHandler extends ModelHandlerBase<DummyModel> {

        TestHandler(DummyModel model) {
            super(model);
        }

        // The real ModelHandlerBase may declare abstract methods; we provide no‑op
        // implementations so the class can be instantiated.
        @Override
        public void handleModel() {
            // no‑op for test
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a dummy model and a concrete handler instance.
        DummyModel dummyModel = new DummyModel();
        TestHandler handler = new TestHandler(dummyModel);

        // Act: obtain the string representation.
        String result = handler.toString();

        // Assert: the format should be "<simple class name>[<model.toString()>]".
        assertEquals("TestHandler[DummyModel]", result);
    }
}
