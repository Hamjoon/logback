package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context required by the ElseModelHandler constructor
        Context context = new LoggerContext();
        ElseModelHandler handler = new ElseModelHandler(context);

        // Act
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert
        assertEquals("ElseModelHandler should support ElseModel class",
                     ElseModel.class, supportedClass);
    }
}
