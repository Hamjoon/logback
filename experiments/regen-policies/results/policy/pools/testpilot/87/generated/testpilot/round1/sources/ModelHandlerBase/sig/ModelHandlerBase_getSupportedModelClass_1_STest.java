package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ModelHandlerBase}.
 * A concrete subclass is created that supplies a dummy {@link Model} implementation.
 */
public class ModelHandlerBase_getSupportedModelClass_1_STest {

    /** Simple {@link Model} implementation used only for the test. */
    public static class DummyModel implements Model {
        // No behaviour required – marker implementation.
    }

    /**
     * Concrete {@link ModelHandlerBase} that declares {@link DummyModel} as the supported model.
     * The constructor forwards the model class to the base implementation.
     */
    public static class DummyHandler extends ModelHandlerBase<DummyModel> {

        public DummyHandler() {
            // The base class expects the concrete model class in its constructor.
            super(DummyModel.class);
        }

        /** Exposes the protected method so the test can invoke it. */
        public Class<? extends Model> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange – create the handler and give it a mock Context (not used by the method under test)
        DummyHandler handler = new DummyHandler();
        Context mockContext = Mockito.mock(Context.class);
        handler.setContext(mockContext);

        // Act – retrieve the supported model class via the public wrapper
        Class<? extends Model> supportedClass = handler.exposeSupportedModelClass();

        // Assert – the returned class must be exactly DummyModel.class
        assertEquals(DummyModel.class, supportedClass);
    }
}
