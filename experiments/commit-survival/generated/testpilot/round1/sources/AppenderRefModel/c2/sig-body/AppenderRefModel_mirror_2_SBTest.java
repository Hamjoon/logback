package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link AppenderRefModel}.
 * The test creates a source instance, populates its {@code ref} field via reflection,
 * invokes the protected method on a target instance (exposed through a test‑only subclass),
 * and finally verifies that the {@code ref} value has been copied.
 */
public class AppenderRefModel_mirror_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code mirror(Model)} method
     * publicly accessible for testing purposes.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        /** expose the protected mirror method */
        public void invokeMirror(AppenderRefModel that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source model with a known ref value
        AppenderRefModel source = new AppenderRefModel();
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        String expectedRef = "myAppenderRef";
        refField.set(source, expectedRef);

        // target model that will receive the mirrored state
        TestableAppenderRefModel target = new TestableAppenderRefModel();

        // ----- act -----------------------------------------------------------
        target.invokeMirror(source);

        // ----- assert ---------------------------------------------------------
        // verify that the ref field has been copied
        String actualRef = (String) refField.get(target);
        assertEquals("The 'ref' field should be mirrored from source to target", expectedRef, actualRef);
    }
}
