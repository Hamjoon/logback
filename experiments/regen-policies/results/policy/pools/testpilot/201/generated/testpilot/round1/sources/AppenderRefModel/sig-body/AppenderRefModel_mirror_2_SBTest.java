package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link AppenderRefModel}.
 * The test uses a small public wrapper subclass to expose the protected method.
 */
public class AppenderRefModel_mirror_2_SBTest {

    /**
     * Wrapper that makes the protected {@code mirror(Model)} method accessible.
     */
    private static class ExposedAppenderRefModel extends AppenderRefModel {
        /** expose the protected mirror method */
        public void mirrorPublic(AppenderRefModel that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        // source model with a specific ref value
        AppenderRefModel source = new AppenderRefModel();
        setRefField(source, "sourceAppender");

        // target model with a different initial ref value
        ExposedAppenderRefModel target = new ExposedAppenderRefModel();
        setRefField(target, "initialAppender");

        // --- act -------------------------------------------------------------
        target.mirrorPublic(source);

        // --- assert ----------------------------------------------------------
        // after mirroring, the target's ref must be equal to the source's ref
        assertEquals("sourceAppender", getRefField(target));

        // also verify that mirroring a null ref works (target should become null)
        setRefField(source, null);
        target.mirrorPublic(source);
        assertNull(getRefField(target));
    }

    /** Helper to set the private/protected {@code ref} field via reflection. */
    private static void setRefField(AppenderRefModel model, String value) throws Exception {
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        refField.set(model, value);
    }

    /** Helper to read the private/protected {@code ref} field via reflection. */
    private static String getRefField(AppenderRefModel model) throws Exception {
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        return (String) refField.get(model);
    }
}
