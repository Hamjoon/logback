package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 *
 * The test creates a concrete anonymous subclass of the analyser so that the
 * protected {@code addError(String)} method can be observed.  The private
 * {@code modelClass} field is set via reflection to a dummy {@link Model}
 * implementation.  The method is then invoked through reflection for both a
 * supported and an unsupported model instance.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_SBTest {

    @Test
    public void testIsSupportedModelType() throws Exception {

        // -----------------------------------------------------------------
        // 1. Dummy model type that will be considered the only supported type
        // -----------------------------------------------------------------
        class DummyModel implements Model { }

        // -----------------------------------------------------------------
        // 2. Create a concrete analyser that records the error message
        // -----------------------------------------------------------------
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser() {
            private String lastError;

            @Override
            protected void addError(String msg) {
                this.lastError = msg;
            }

            String getLastError() {
                return lastError;
            }
        };

        // -----------------------------------------------------------------
        // 3. Force the private field 'modelClass' to point to DummyModel.class
        // -----------------------------------------------------------------
        Field modelClassField = RefContainerDependencyAnalyser.class
                .getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        modelClassField.set(analyser, DummyModel.class);

        // -----------------------------------------------------------------
        // 4. Obtain the protected method via reflection
        // -----------------------------------------------------------------
        Method isSupportedMethod = RefContainerDependencyAnalyser.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 5. Prepare a supported model instance (instanceof DummyModel)
        // -----------------------------------------------------------------
        Model supportedModel = new DummyModel();
        boolean supportedResult = (Boolean) isSupportedMethod.invoke(analyser, supportedModel);
        assertTrue("The method should return true for a supported model type", supportedResult);

        // -----------------------------------------------------------------
        // 6. Prepare an unsupported model instance (a mock that does NOT extend DummyModel)
        // -----------------------------------------------------------------
        Model unsupportedModel = Mockito.mock(Model.class);
        boolean unsupportedResult = (Boolean) isSupportedMethod.invoke(analyser, unsupportedModel);
        assertFalse("The method should return false for an unsupported model type", unsupportedResult);

        // -----------------------------------------------------------------
        // 7. Verify that an appropriate error message was recorded
        // -----------------------------------------------------------------
        String errorMsg = ((RefContainerDependencyAnalyser) analyser).getClass()
                .getDeclaredMethod("getLastError")
                .invoke(analyser)
                .toString();

        assertThat("Error message should mention the expected model class name",
                errorMsg, containsString(DummyModel.class.getName()));
        assertThat(errorMsg, startsWith("This handler can only handle models of type"));
    }
}
