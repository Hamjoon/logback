package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ParamModelHandler}.
 * The test resides in the same package, therefore the protected method is directly accessible.
 */
public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create mocks for the constructor parameters required by ParamModelHandler
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Act: instantiate the handler and invoke the protected method
        ParamModelHandler handler = new ParamModelHandler(mockContext, mockCache);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the method must return ParamModel.class
        assertNotNull("Supported class should not be null", supportedClass);
        assertEquals("Supported class should be ParamModel.class", ParamModel.class, supportedClass);
    }
}
