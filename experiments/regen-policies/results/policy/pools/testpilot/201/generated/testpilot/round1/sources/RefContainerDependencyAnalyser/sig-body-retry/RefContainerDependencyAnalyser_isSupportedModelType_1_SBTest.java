package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RefContainerDependencyAnalyser_isSupportedModelType_1_SBTest {

    /**
     * Dummy model that will be the *only* supported type for the analyser.
     */
    static class DummyModel extends Model {
        // Model in logback‑core is an abstract class without abstract members,
        // so no additional implementation is required.
    }

    @Test
    public void testIsSupportedModelType() throws Exception {

        // -----------------------------------------------------------------
        // 1. Create a concrete analyser that records the error message.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(mockContext,
                DummyModel.class) {

            private String lastError;

            @Override
            public void addError(String msg) {          // must be public – matches ContextAware
                this.lastError = msg;
            }

            public String getLastError() {
                return lastError;
            }
        };

        // -----------------------------------------------------------------
        // 2. (Optional) make sure the private field `modelClass` really points
        //    to DummyModel.class – the constructor already does this, but we
        //    keep the reflective assignment to stay close to the original test.
        // -----------------------------------------------------------------
        Field modelClassField = RefContainerDependencyAnalyser.class
                .getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        modelClassField.set(analyser, DummyModel.class);

        // -----------------------------------------------------------------
        // 3. Obtain the protected method via reflection.
        // -----------------------------------------------------------------
        Method isSupportedMethod = RefContainerDependencyAnalyser.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 4. Supported model instance (instanceof DummyModel).
        // -----------------------------------------------------------------
        Model supportedModel = new DummyModel();
        boolean supportedResult = (Boolean) isSupportedMethod.invoke(analyser, supportedModel);
        assertTrue("The method should return true for a supported model type", supportedResult);

        // -----------------------------------------------------------------
        // 5. Unsupported model instance (a mock that does NOT extend DummyModel).
        // -----------------------------------------------------------------
        Model unsupportedModel = Mockito.mock(Model.class);
        boolean unsupportedResult = (Boolean) isSupportedMethod.invoke(analyser, unsupportedModel);
        assertFalse("The method should return false for an unsupported model type", unsupportedResult);

        // -----------------------------------------------------------------
        // 6. Verify that an appropriate error message was recorded.
        // -----------------------------------------------------------------
        String errorMsg = ((RefContainerDependencyAnalyser) analyser).getClass()
                .getMethod("getLastError")
                .invoke(analyser)
                .toString();

        assertThat("Error message should mention the expected model class name",
                errorMsg, containsString(DummyModel.class.getName()));
        assertThat(errorMsg, startsWith("This handler can only handle models of type"));
    }
}
