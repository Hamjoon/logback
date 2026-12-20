package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ModelHandlerBase}.
 */
public class ModelHandlerBase_getSupportedModelClass_1_STest {

    /**
     * Minimal {@link Model} implementation used for the test.
     */
    public static class DummyModel extends Model {
        // No additional behaviour required for this test.
    }

    /**
     * Concrete handler that extends {@link ModelHandlerBase} for {@link DummyModel}.
     * The {@code handle} method is a no‑op because the test only concerns the
     * {@code getSupportedModelClass()} method.
     */
    public static class DummyHandler extends ModelHandlerBase {

        public DummyHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(Model model, ModelInterpretationContext mic) {
            // No‑op – not needed for this test.
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            // Return the class that this handler supports.
            return DummyModel.class;
        }
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange – create a handler instance (Context can be a mock, it is not used here)
        Context mockContext = Mockito.mock(Context.class);
        DummyHandler handler = new DummyHandler(mockContext);

        // Act – invoke the protected method via reflection
        Method getSupportedModelClass = ModelHandlerBase.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);
        Class<?> result = (Class<?>) getSupportedModelClass.invoke(handler);

        // Assert – the returned class must be the DummyModel class
        assertEquals(DummyModel.class, result);
    }
}
