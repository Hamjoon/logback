package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.fail;

/**
 * Unit test for {@link SerializeModelModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SerializeModelModelHandler_handle_2_STest {

    /**
     * A simple dummy class that can be instantiated via reflection.
     */
    public static class Dummy {
        // no‑arg constructor is sufficient
    }

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // Create a real SerializeModelModel and set the class name to Dummy
        SerializeModelModel model = new SerializeModelModel();
        model.setClassName(Dummy.class.getName());

        // Create the handler under test – it requires a Context in its constructor
        SerializeModelModelHandler handler = new SerializeModelModelHandler(ctx);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        try {
            handler.handle(mic, model);
        } catch (Exception e) {
            // The handler should not throw any exception for a valid model
            fail("handle() threw an unexpected exception: " + e);
        }

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the Context received a putObject call with the key
        // "serialization" and an instance of Dummy.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(ctx).putObject(Mockito.eq("serialization"), captor.capture());

        Object storedObject = captor.getValue();
        assertThat("The object stored in the context should be an instance of Dummy",
                storedObject, instanceOf(Dummy.class));
    }
}
