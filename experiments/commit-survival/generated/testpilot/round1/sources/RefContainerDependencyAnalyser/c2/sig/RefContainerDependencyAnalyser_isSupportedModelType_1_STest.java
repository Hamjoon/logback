package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.  Because the method is protected we
 * expose it via an anonymous subclass that provides a public delegating method.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    /**
     * Simple concrete subclass that makes the protected method accessible for testing.
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {
        public boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    @Test
    public void testIsSupportedModelType() {
        TestAnalyser analyser = new TestAnalyser();

        // 1. A generic mock Model should not be recognised as a supported type.
        Model genericMock = Mockito.mock(Model.class);
        boolean genericResult = analyser.callIsSupportedModelType(genericMock);
        assertFalse("A generic Model instance should not be supported", genericResult);

        // 2. Passing null should be handled gracefully and return false rather than throwing.
        boolean nullResult = analyser.callIsSupportedModelType(null);
        assertFalse("Null Model should not be supported", nullResult);
    }
}
