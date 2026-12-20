package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link DefineModel}.
 * The test verifies that the {@code scopeStr} field is correctly copied
 * from the source model to the target model.
 */
public class DefineModel_mirror_2_SBTest {

    /**
     * Subclass of {@link DefineModel} that exposes the protected {@code mirror}
     * method for testing purposes.
     */
    private static class TestDefineModel extends DefineModel {
        /** Calls the protected {@code mirror} implementation. */
        void invokeMirror(DefineModel that) {
            // The protected method is visible to this subclass.
            this.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Create source model and set its scopeStr to a known value.
        TestDefineModel source = new TestDefineModel();
        Field scopeField = DefineModel.class.getDeclaredField("scopeStr");
        scopeField.setAccessible(true);
        scopeField.set(source, "expectedScope");

        // Create target model with a different initial value.
        TestDefineModel target = new TestDefineModel();
        scopeField.set(target, "initialScope");

        // Perform the mirror operation.
        target.invokeMirror(source);

        // Verify that the target's scopeStr now matches the source's value.
        assertEquals("expectedScope", scopeField.get(target));
    }
}
