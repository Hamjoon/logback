package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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
     */
    private static class TestHandler extends ModelHandlerBase<Model> {
        TestHandler(Context context) {
            // ModelHandlerBase extends ContextAwareBase which provides setContext(...)
            setContext(context);
        }
    }

    @Test
    public void testToString() {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(mockModel.toString()).thenReturn("MockModel");

        // Act: create the handler, inject the model and call toString()
        TestHandler handler = new TestHandler(mockContext);
        handler.setModel(mockModel);
        String actual = handler.toString();

        // Assert: the string should contain the concrete class name and the model's toString()
        String expected = handler.getClass().getSimpleName() + "[MockModel]";
        assertEquals(expected, actual);
    }
}
