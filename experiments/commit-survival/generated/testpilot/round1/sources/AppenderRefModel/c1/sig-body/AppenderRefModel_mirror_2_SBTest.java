package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link AppenderRefModel}.
 * The test uses a small concrete subclass that exposes a public wrapper around the
 * protected method, allowing us to invoke it from the test code.
 */
public class AppenderRefModel_mirror_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code mirror} method
     * accessible for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        void invokeMirror(AppenderRefModel other) {
            // call the protected method defined in AppenderRefModel
            super.mirror(other);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a source model with a non‑null ref value.
        // --------------------------------------------------------------------
        AppenderRefModel source = new AppenderRefModel();
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        refField.set(source, "myAppender");

        // --------------------------------------------------------------------
        // Mirror into a fresh target model and verify the ref was copied.
        // --------------------------------------------------------------------
        TestableAppenderRefModel target = new TestableAppenderRefModel();
        // ensure target starts with a different value (null) to make the copy observable
        refField.set(target, null);
        target.invokeMirror((AppenderRefModel) source);
        assertEquals("The ref field should be copied from source to target",
                "myAppender", refField.get(target));

        // --------------------------------------------------------------------
        // Now set the source ref to null and mirror again; the target must become null.
        // --------------------------------------------------------------------
        refField.set(source, null);
        target.invokeMirror((AppenderRefModel) source);
        assertNull("When source.ref is null, target.ref must become null after mirroring",
                refField.get(target));
    }
}
