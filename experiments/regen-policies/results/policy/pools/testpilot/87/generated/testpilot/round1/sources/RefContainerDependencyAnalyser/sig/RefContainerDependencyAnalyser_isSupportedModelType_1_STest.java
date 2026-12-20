package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    /**
     * Subclass that exposes the protected {@code isSupportedModelType} method for testing.
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {
        public boolean isSupportedModelTypePublic(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() {
        TestAnalyser analyser = new TestAnalyser();

        // 1. Null model should not be supported.
        assertFalse("null model must be unsupported", analyser.isSupportedModelTypePublic(null));

        // 2. A generic Model mock (does NOT implement RefContainer) should be unsupported.
        Model genericModel = mock(Model.class);
        assertFalse("generic Model should be unsupported", analyser.isSupportedModelTypePublic(genericModel));

        // 3. A Model mock that also implements RefContainer should be supported.
        Model refContainerModel = mock(Model.class, withSettings().extraInterfaces(RefContainer.class));
        assertTrue("Model implementing RefContainer should be supported",
                analyser.isSupportedModelTypePublic(refContainerModel));
    }
}
