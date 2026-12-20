package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ModelHandlerBase#toString()}.
 */
public class ModelHandlerBase_toString_4_STest {

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} so that we can
     * instantiate it and exercise the {@code toString()} implementation.
     *
     * The real {@code ModelHandlerBase} class in this version of Logback is not
     * generic and does not expose a public {@code setModel} method.  To keep the
     * test focused on the {@code toString()} logic we provide a tiny subclass
     * that:
     * <ul>
     *   <li>exposes a {@code setModel(Model)} method that assigns the protected
     *       {@code model} field defined in {@code ModelHandlerBase}</li>
     *   <li>implements the abstract {@code handle(Model)} method with a no‑op</li>
     * </ul>
     */
    private static class TestHandler extends ModelHandlerBase {
        TestHandler() {
            // No special initialisation required.
        }

        /** Expose a way to set the protected {@code model} field. */
        public void setModel(Model model) {
            this.model = model;   // 'model' is protected in ModelHandlerBase
        }

        /** Required abstract method – not used in this test. */
        @Override
        public void handle(Model model) {
            // no‑op
        }
    }

    @Test
    public void testToString() {
        // Arrange: mock the required collaborator
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.toString()).thenReturn("MockModel");

        // Act: create the handler, inject the model and call toString()
        TestHandler handler = new TestHandler();
        handler.setModel(mockModel);
        String actual = handler.toString();

        // Assert: the string should contain the concrete class name and the model's toString()
        String expected = handler.getClass().getSimpleName() + "[MockModel]";
        assertEquals(expected, actual);
    }
}
