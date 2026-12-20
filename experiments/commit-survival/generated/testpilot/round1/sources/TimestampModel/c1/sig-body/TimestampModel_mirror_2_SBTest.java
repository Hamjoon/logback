package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test sets up a source {@code TimestampModel} with known field values,
 * invokes {@code mirror} on a target instance via reflection, and then
 * verifies that the target's fields have been copied correctly.
 */
public class TimestampModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target instances
        TimestampModel source = new TimestampModel();
        TimestampModel target = new TimestampModel();

        // Populate source fields (they are protected/private in the real class)
        setField(source, "datePattern", "yyyy-MM-dd");
        setField(source, "timeReference", "LOCAL");
        setField(source, "scopeStr", "someScope");

        // Act: invoke the protected mirror method on the target, passing the source
        Method mirrorMethod = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Assert: the target's fields must now match the source's fields
        assertEquals("yyyy-MM-dd", getField(target, "datePattern"));
        assertEquals("LOCAL", getField(target, "timeReference"));
        assertEquals("someScope", getField(target, "scopeStr"));
    }

    /** Helper to set a (possibly non‑public) field via reflection. */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    /** Helper to retrieve a (possibly non‑public) field value via reflection. */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
