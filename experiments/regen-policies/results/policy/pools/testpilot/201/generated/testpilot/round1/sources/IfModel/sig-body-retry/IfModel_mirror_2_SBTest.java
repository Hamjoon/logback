package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link IfModel}.
 * The test creates a source {@code IfModel}, populates its internal state,
 * invokes {@code mirror} on a target instance via a public wrapper, and
 * verifies that the state has been copied correctly.
 */
public class IfModel_mirror_2_SBTest {

    /**
     * Subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestableIfModel extends IfModel {
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        TestableIfModel source = new TestableIfModel();

        // Use reflection to set the private fields that mirror copies.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(source, "myCondition");

        // Obtain an arbitrary enum constant from BranchState without referring to a
        // specific constant name (the enum may differ between Logback versions).
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        Object anyBranchState = IfModel.BranchState.values()[0];
        branchStateField.set(source, anyBranchState);

        TestableIfModel target = new TestableIfModel();

        // --- act -------------------------------------------------------------
        target.callMirror(source);

        // --- assert ----------------------------------------------------------
        assertEquals("myCondition", conditionField.get(target));
        assertEquals(anyBranchState, branchStateField.get(target));
    }
}
