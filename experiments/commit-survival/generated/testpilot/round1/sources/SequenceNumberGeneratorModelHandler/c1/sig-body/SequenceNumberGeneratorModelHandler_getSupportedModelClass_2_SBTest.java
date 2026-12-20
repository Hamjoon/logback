package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests the {@code getSupportedModelClass()} method of
 * {@link SequenceNumberGeneratorModelHandler}.
 *
 * The method is {@code protected}, therefore the test accesses it via reflection.
 */
public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a handler instance. The real handler expects a Context, so we mock it.
        Context mockContext = Mockito.mock(Context.class);
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Act: invoke the protected method via reflection.
        Method method = SequenceNumberGeneratorModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SequenceNumberGeneratorModel> result =
                (Class<SequenceNumberGeneratorModel>) method.invoke(handler);

        // Assert: the returned class must be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel.class",
                SequenceNumberGeneratorModel.class, result);
    }
}
