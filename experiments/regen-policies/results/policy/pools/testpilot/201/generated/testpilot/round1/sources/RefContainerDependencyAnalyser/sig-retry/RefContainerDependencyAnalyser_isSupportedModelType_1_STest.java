package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainerModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
     * <p>
     * {@link RefContainerDependencyAnalyser} does not have a no‑arg constructor;
     * it requires a {@link Context} and the concrete model class it should work
     * with.  The test supplies a mocked {@code Context} and the {@code Model}
     * class as the target type.
     * </p>
     */
    private static class TestableAnalyser extends RefContainerDependencyAnalyser {
        TestableAnalyser(Context context) {
            super(context, Model.class);
        }

        boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // Mock the required Context
        Context mockContext = Mockito.mock(Context.class);
        TestableAnalyser analyser = new TestableAnalyser(mockContext);

        // A generic Model should NOT be supported
        Model genericModel = Mockito.mock(Model.class);
        assertFalse("Generic Model should not be supported",
                analyser.callIsSupportedModelType(genericModel));

        // A RefContainerModel should be supported
        RefContainerModel supportedModel = Mockito.mock(RefContainerModel.class);
        assertTrue("RefContainerModel should be supported",
                analyser.callIsSupportedModelType(supportedModel));
    }
}
