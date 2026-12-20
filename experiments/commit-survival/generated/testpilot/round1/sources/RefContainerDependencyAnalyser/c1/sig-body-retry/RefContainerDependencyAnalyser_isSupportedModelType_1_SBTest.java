package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 *
 * The test creates a concrete subclass that exposes the protected method,
 * injects a specific {@code modelClass} value via reflection and verifies
 * both the {@code true} and {@code false} branches, including the call to
 * {@code addError(String)} on the error path.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_SBTest {

    /** Minimal {@link Model} implementation used for the positive test case. */
    static class DummyModel extends Model {
        // No behaviour required for this test.
    }

    /**
     * Concrete subclass that makes the protected {@code isSupportedModelType}
     * method publicly accessible.
     */
    static class TestAnalyser extends RefContainerDependencyAnalyser {

        /** Constructor matching the superclass requirements. */
        TestAnalyser(Context context) {
            // The second argument (model class) will be overwritten via reflection
            // in the test, so we can pass any placeholder (e.g. Object.class).
            super(context, Object.class);
        }

        /** Delegates to the protected method in the superclass. */
        public boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a TestAnalyser instance and set its internal modelClass field
        // to DummyModel.class via reflection.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestAnalyser analyser = new TestAnalyser(mockContext);

        Field modelClassField = RefContainerDependencyAnalyser.class
                .getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        modelClassField.set(analyser, DummyModel.class);

        // Spy on the analyser so we can verify calls to addError(...)
        TestAnalyser spyAnalyser = Mockito.spy(analyser);

        // --------------------------------------------------------------------
        // Positive case: the supplied model is an instance of DummyModel.
        // --------------------------------------------------------------------
        Model goodModel = new DummyModel();
        assertTrue("Expected true when model is instance of the configured type",
                spyAnalyser.callIsSupportedModelType(goodModel));
        // No error should have been recorded.
        Mockito.verify(spyAnalyser, Mockito.never())
                .addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // Negative case: the supplied model is NOT an instance of DummyModel.
        // --------------------------------------------------------------------
        Model badModel = Mockito.mock(Model.class);
        assertFalse("Expected false when model is NOT instance of the configured type",
                spyAnalyser.callIsSupportedModelType(badModel));
        // Verify that addError was called with the expected message fragment.
        Mockito.verify(spyAnalyser).addError(argThat(
                msg -> msg != null && msg.contains("This handler can only handle models of type")));
    }
}
