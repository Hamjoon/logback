package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyser_isSupportedModelType_1_SBTest {

    /**
     * Minimal concrete subclass so that we can instantiate {@link RefContainerDependencyAnalyser}.
     * The abstract {@code process(Model)} method (if any) is implemented as a no‑op.
     */
    private static class DummyAnalyser extends RefContainerDependencyAnalyser {

        DummyAnalyser(Context context) {
            // The real analyser expects the model class it works with as a second argument.
            // For the purpose of the test we can pass {@code Model.class} – the actual value
            // will be overwritten via reflection in the test cases.
            super(context, Model.class);
        }

        @Override
        protected void process(Model model) throws Exception {
            // no‑op – we only need the analyser to be instantiable.
        }
    }

    @Test
    public void testIsSupportedModelType() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a dummy analyser and a mock Model instance
        // --------------------------------------------------------------------
        DummyAnalyser analyser = new DummyAnalyser(null);
        Model mockModel = Mockito.mock(Model.class);

        // --------------------------------------------------------------------
        // 1️⃣  Positive case – the analyser should accept the model when the
        //     internal {@code modelClass} field matches the model's type.
        // --------------------------------------------------------------------
        // set the protected field 'modelClass' to Model.class via reflection
        Field modelClassField = RefContainerDependencyAnalyser.class.getDeclaredField("modelClass");
        modelClassField.setAccessible(true);
        modelClassField.set(analyser, Model.class);

        // invoke the protected method (package‑private access is allowed here)
        boolean resultTrue = analyser.isSupportedModelType(mockModel);
        assertTrue("Expected true when modelClass is Model.class", resultTrue);

        // --------------------------------------------------------------------
        // 2️⃣  Negative case – the analyser should reject the model when the
        //     internal {@code modelClass} does not match the model's type.
        // --------------------------------------------------------------------
        // change the field to a type that the mock does NOT extend (e.g. String)
        modelClassField.set(analyser, String.class);

        boolean resultFalse = analyser.isSupportedModelType(mockModel);
        assertFalse("Expected false when modelClass is String.class", resultFalse);
    }
}
