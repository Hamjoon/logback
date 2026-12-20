package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Test that {@link AppenderRefModelHandler#getSupportedModelClass()} returns the correct
 * {@link AppenderRefModel} class.
 *
 * The original test failed because {@link AppenderRefModelHandler} does not have a
 * no‑arg constructor – it requires a {@link Context} instance.  For the purpose of this
 * test the context is not used, so we provide a Mockito mock (or you could pass {@code null}
 * if the implementation tolerates it).
 */
public class AppenderRefModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a mock Context and the handler under test
        Context mockContext = mock(Context.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(mockContext);

        // Act: invoke the method we want to verify
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly AppenderRefModel.class
        assertEquals("Supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, result);
    }
}
