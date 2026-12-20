package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link ImportModel}.
 * The test verifies that the {@code className} property is correctly copied from the
 * source model to the target model.
 */
public class ImportModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create source and target ImportModel instances
        ImportModel source = new ImportModel();
        ImportModel target = new ImportModel();

        // Use reflection to set the private/protected 'className' field on the source
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(source, "com.example.Foo");
        // Initialise target with a different value to ensure the copy really happens
        classNameField.set(target, "initial.value");

        // Invoke the protected mirror method via reflection
        Method mirrorMethod = ImportModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify that the target's className now matches the source's className
        String targetClassName = (String) classNameField.get(target);
        String sourceClassName = (String) classNameField.get(source);
        assertEquals("mirror should copy className from source to target", sourceClassName, targetClassName);
    }
}
