package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 *
 * The test creates an anonymous subclass that exposes the protected method
 * and verifies that it returns {@code true} for a {@link RefContainerModel}
 * instance and {@code false} for a generic {@link Model} mock.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    /**
     * Exposes the protected {@code isSupportedModelType} method.
     */
    private static class TestableAnalyser extends RefContainerDependencyAnalyser {
        boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() {
        TestableAnalyser analyser = new TestableAnalyser();

        // a generic Model should NOT be supported
        Model genericModel = Mockito.mock(Model.class);
        assertFalse("Generic Model should not be supported",
                analyser.callIsSupportedModelType(genericModel));

        // a RefContainerModel should be supported
        RefContainerModel supportedModel = Mockito.mock(RefContainerModel.class);
        assertTrue("RefContainerModel should be supported",
                analyser.callIsSupportedModelType(supportedModel));
    }
}
