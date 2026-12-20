package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    /**
     * Subclass that supplies the required constructor arguments and exposes the
     * protected {@code isSupportedModelType} method for testing.
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {

        TestAnalyser() {
            // The real analyser expects a Context and the model class it works with.
            // Both can be safely mocked for the purpose of this unit test.
            super(mock(Context.class), Model.class);
        }

        public boolean isSupportedModelTypePublic(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() throws Exception {
        TestAnalyser analyser = new TestAnalyser();

        // 1. Null model should not be supported.
        assertFalse("null model must be unsupported",
                analyser.isSupportedModelTypePublic(null));

        // 2. A generic Model mock (does NOT implement RefContainer) should be unsupported.
        Model genericModel = mock(Model.class);
        assertFalse("generic Model should be unsupported",
                analyser.isSupportedModelTypePublic(genericModel));

        // 3. A Model mock that also implements RefContainer should be supported.
        // The RefContainer interface lives in the same package as Model, but we avoid a
        // direct compile‑time dependency by loading it reflectively.
        Class<?> refContainerClass = Class.forName("ch.qos.logback.core.model.RefContainer");
        Model refContainerModel = mock(Model.class,
                withSettings().extraInterfaces(refContainerClass));
        assertTrue("Model implementing RefContainer should be supported",
                analyser.isSupportedModelTypePublic(refContainerModel));
    }
}
