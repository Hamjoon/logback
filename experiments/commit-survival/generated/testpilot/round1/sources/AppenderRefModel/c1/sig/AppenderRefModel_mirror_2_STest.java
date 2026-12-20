package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link AppenderRefModel}.
 * The method is exercised via a small public wrapper subclass.
 */
public class AppenderRefModel_mirror_2_STest {

    /**
     * Simple subclass that exposes the protected {@code mirror} method as public.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        public void publicMirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * Verifies that {@code mirror} copies all relevant mutable state from the source
     * model to the target model.
     */
    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        TestableAppenderRefModel source = new TestableAppenderRefModel();
        TestableAppenderRefModel target = new TestableAppenderRefModel();

        // Populate source with a couple of typical properties.
        // The real AppenderRefModel has setters for these properties; if they
        // are not present we fall back to reflection.
        try {
            source.setRef("FILE");
            source.setLevel("DEBUG");
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety‑net.
            setField(source, "ref", "FILE");
            setField(source, "level", "DEBUG");
        }

        // Ensure target starts with different values (or null) so that we can
        // detect a change after mirroring.
        try {
            target.setRef("CONSOLE");
            target.setLevel("INFO");
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            setField(target, "ref", "CONSOLE");
            setField(target, "level", "INFO");
        }

        // --- act -------------------------------------------------------------
        target.publicMirror(source);

        // --- assert ----------------------------------------------------------
        // Verify that the values have been copied.
        assertEquals("FILE", getField(target, "ref"));
        assertEquals("DEBUG", getField(target, "level"));
    }

    // -----------------------------------------------------------------------
    // Helper methods that use reflection to get / set private fields when
    // the public API is not available. They are tolerant of field‑name changes
    // by searching the class hierarchy.
    // -----------------------------------------------------------------------
    private static void setField(Object obj, String name, Object value) throws Exception {
        Field f = findField(obj.getClass(), name);
        f.setAccessible(true);
        f.set(obj, value);
    }

    private static Object getField(Object obj, String name) throws Exception {
        Field f = findField(obj.getClass(), name);
        f.setAccessible(true);
        return f.get(obj);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
