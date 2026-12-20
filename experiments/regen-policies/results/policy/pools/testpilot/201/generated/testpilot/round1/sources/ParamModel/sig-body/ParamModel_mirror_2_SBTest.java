package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_SBTest {

    @Test
    public void testMirror() {
        // Arrange: create a source ParamModel and set its value
        ParamModel source = new ParamModel();
        // use the public API if available; otherwise fall back to reflection
        try {
            source.getClass().getMethod("setValue", String.class).invoke(source, "sourceValue");
        } catch (Exception e) {
            // If there is no setter, set the field directly via reflection
            try {
                java.lang.reflect.Field valueField = ParamModel.class.getDeclaredField("value");
                valueField.setAccessible(true);
                valueField.set(source, "sourceValue");
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set value on source ParamModel", ex);
            }
        }

        // Create a target ParamModel with a different initial value
        ParamModel target = new ParamModel();
        try {
            target.getClass().getMethod("setValue", String.class).invoke(target, "initialTargetValue");
        } catch (Exception e) {
            try {
                java.lang.reflect.Field valueField = ParamModel.class.getDeclaredField("value");
                valueField.setAccessible(true);
                valueField.set(target, "initialTargetValue");
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set value on target ParamModel", ex);
            }
        }

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's value should now equal the source's value
        try {
            String mirroredValue = (String) target.getClass().getMethod("getValue").invoke(target);
            assertEquals("sourceValue", mirroredValue);
        } catch (Exception e) {
            try {
                java.lang.reflect.Field valueField = ParamModel.class.getDeclaredField("value");
                valueField.setAccessible(true);
                String mirroredValue = (String) valueField.get(target);
                assertEquals("sourceValue", mirroredValue);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to retrieve value from target ParamModel", ex);
            }
        }

        // Additionally, ensure that the source object remains unchanged
        try {
            String sourceValue = (String) source.getClass().getMethod("getValue").invoke(source);
            assertEquals("sourceValue", sourceValue);
        } catch (Exception e) {
            try {
                java.lang.reflect.Field valueField = ParamModel.class.getDeclaredField("value");
                valueField.setAccessible(true);
                String sourceValue = (String) valueField.get(source);
                assertEquals("sourceValue", sourceValue);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to retrieve value from source ParamModel", ex);
            }
        }
    }
}
