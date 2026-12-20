package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a Context (required by the handler's constructor) and an instance of the handler
        ContextBase context = new ContextBase();
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Act: invoke the protected method via reflection
        Method method = SequenceNumberGeneratorModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SequenceNumberGeneratorModel> result =
                (Class<SequenceNumberGeneratorModel>) method.invoke(handler);

        // Assert: the returned class should be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, result);
    }
}
