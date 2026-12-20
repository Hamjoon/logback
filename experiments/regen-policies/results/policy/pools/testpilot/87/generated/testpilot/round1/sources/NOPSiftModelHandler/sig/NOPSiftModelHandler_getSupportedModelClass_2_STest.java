package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.NOPSiftModelHandler;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the handler
        NOPSiftModelHandler handler = new NOPSiftModelHandler();

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        Class<?> supportedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the returned class should be SiftModel.class
        assertEquals("The supported model class should be SiftModel", SiftModel.class, supportedClass);
    }
}
