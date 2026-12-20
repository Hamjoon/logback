package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PropertyModelHandler#getSupportedModelClass()}.
 */
public class PropertyModelHandler_getSupportedModelClass_2_STest {

    /**
     * A concrete subclass that exposes the protected {@code getSupportedModelClass}
     * method as public for testing purposes.
     */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {

        // The real {@code PropertyModelHandler} has a constructor that accepts a Context.
        // We delegate to the super‑constructor with a mocked Context to keep the test
        // independent from the actual logging infrastructure.
        TestablePropertyModelHandler() {
            super(Mockito.mock(Context.class));
        }

        /** Exposes the protected method for the test. */
        public Class<PropertyModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler();

        // Act
        Class<PropertyModel> supportedClass = handler.exposeGetSupportedModelClass();

        // Assert
        assertEquals("The supported model class should be PropertyModel.class",
                PropertyModel.class, supportedClass);
        // Additional sanity check: the returned class must be assignable to PropertyModel
        assertTrue("Returned class must be assignable to PropertyModel",
                PropertyModel.class.isAssignableFrom(supportedClass));
    }
}
