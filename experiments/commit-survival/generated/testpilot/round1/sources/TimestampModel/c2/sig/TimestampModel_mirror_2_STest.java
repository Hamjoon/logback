package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test creates a source {@code TimestampModel}, injects a value into its
 * private {@code pattern} field via reflection, invokes {@code mirror} on a
 * fresh target instance and then verifies that the target now contains the
 * same pattern value.
 */
public class TimestampModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source model and set its private 'pattern' field
        TimestampModel source = new TimestampModel();
        Field patternField = TimestampModel.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String expectedPattern = "yyyy-MM-dd HH:mm:ss,SSS";
        patternField.set(source, expectedPattern);

        // Act: create a fresh target and invoke the protected mirror method
        TimestampModel target = new TimestampModel();
        // mirror is protected, so we use reflection to call it
        java.lang.reflect.Method mirrorMethod = TimestampModel.class
                .getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Assert: the target's 'pattern' field should now equal the source's value
        String actualPattern = (String) patternField.get(target);
        assertEquals("The pattern should be copied from source to target via mirror()", 
                     expectedPattern, actualPattern);
    }
}
