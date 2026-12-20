package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#mirror(Model)}.
 */
public class ComponentModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create source and target ComponentModel instances
        ComponentModel source = new ComponentModel();
        ComponentModel target = new ComponentModel();

        // Use reflection to set the protected 'className' field on both objects
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(source, "com.example.SourceClass");
        classNameField.set(target, "com.example.TargetClass");

        // Verify initial state is different
        assertEquals("com.example.SourceClass", classNameField.get(source));
        assertEquals("com.example.TargetClass", classNameField.get(target));

        // Invoke the protected mirror method (allowed because test is in the same package)
        target.mirror(source);

        // After mirroring, the target's className must be equal to the source's className
        assertEquals("com.example.SourceClass", classNameField.get(target));

        // The source must remain unchanged
        assertEquals("com.example.SourceClass", classNameField.get(source));
    }
}
