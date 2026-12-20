package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code toString()} implementation of {@link ModelHandlerBase}.
 */
public class ModelHandlerBase_toString_4_STest {

    /**
     * A minimal concrete implementation of {@link ModelHandlerBase} so that we can
     * instantiate it and exercise the {@code toString()} method.
     */
    private static class DummyHandler extends ModelHandlerBase {
        DummyHandler(Context context) {
            // ModelHandlerBase (through ContextAwareBase) provides a public
            // setContext method, so we can initialise the context here.
            setContext(context);
        }

        @Override
        public void handle(Model model) {
            // No‑op for the purpose of this test.
        }
    }

    @Test
    public void testToString() {
        // Arrange: mock the required collaborators.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.toString()).thenReturn("myModel");

        // Act: create the handler, inject the model and call toString().
        DummyHandler handler = new DummyHandler(mockContext);
        handler.setModel(mockModel);
        String actual = handler.toString();

        // Assert: the format should be "<simple class name>[<model.toString()>]".
        String expected = "DummyHandler[myModel]";
        assertEquals(expected, actual);
    }
}
