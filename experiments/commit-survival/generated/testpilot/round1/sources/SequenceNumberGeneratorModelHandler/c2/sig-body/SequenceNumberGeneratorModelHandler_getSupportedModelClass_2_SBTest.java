package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the handler
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Act: invoke the protected method via reflection
        Method method = SequenceNumberGeneratorModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SequenceNumberGeneratorModel> result = (Class<SequenceNumberGeneratorModel>) method.invoke(handler);

        // Assert: the returned class should be SequenceNumberGeneratorModel.class
        assertEquals("The supported model class should be SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, result);
    }
}
