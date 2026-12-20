package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code mirror(Model)} method of {@link DefineModel}.
 * The test creates a source {@code DefineModel}, populates its state via the
 * public setters, invokes {@code mirror} on a target instance and then
 * verifies that the target's state matches the source using the public getters.
 */
public class DefineModel_mirror_2_STest {

    /**
     * Subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestableDefineModel extends DefineModel {
        void invokeMirror(Model that) {
            // call the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // --- arrange ---------------------------------------------------------
        // source model with known state
        DefineModel source = new DefineModel();

        // Populate the source using the public API (setters).  These methods are
        // part of the DefineModel contract and therefore stable across
        // implementations.
        source.setName("myName");
        source.setValue("myValue");
        source.setScope("context");

        // target model that will receive the mirrored state
        TestableDefineModel target = new TestableDefineModel();

        // --- act -------------------------------------------------------------
        target.invokeMirror(source);

        // --- assert ----------------------------------------------------------
        // Verify that each property has been copied correctly via the public getters.
        assertEquals("myName", target.getName());
        assertEquals("myValue", target.getValue());
        assertEquals("context", target.getScope());
    }
}
