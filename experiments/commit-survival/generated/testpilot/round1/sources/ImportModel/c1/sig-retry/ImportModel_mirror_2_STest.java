package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ImportModel}.
 * The test creates a source {@code ImportModel}, sets its {@code resource}
 * property via the public setter, invokes the protected {@code mirror}
 * method on a target instance and then verifies that the target's state
 * matches the source.
 */
public class ImportModel_mirror_2_STest {

    /**
     * Helper subclass that makes the protected {@code mirror} method
     * publicly accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        public void invokeMirror(Model that) {
            // The method we are testing is protected in the superclass.
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // ----- arrange -------------------------------------------------------
        // Create the source model and set its resource using the public API.
        ImportModel source = new ImportModel();
        source.setResource("classpath:sample.xml");

        // Create the target model that will receive the mirrored state.
        TestableImportModel target = new TestableImportModel();

        // ----- act -----------------------------------------------------------
        // Mirror the source into the target.
        target.invokeMirror(source);

        // ----- assert --------------------------------------------------------
        // Verify that the target now holds the same resource value as the source.
        assertEquals("classpath:sample.xml", target.getResource());
    }
}
