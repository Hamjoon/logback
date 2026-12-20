package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ImportModel}.
 * The test verifies that the {@code className} field is correctly copied
 * from the source {@code ImportModel} to the target instance.
 */
public class ImportModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create source ImportModel and set its className via reflection
        ImportModel source = new ImportModel();
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(source, "com.example.Foo");

        // Create target ImportModel with a different initial className
        ImportModel target = new ImportModel();
        classNameField.set(target, "original");

        // Invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that the className has been copied from source to target
        String resultingClassName = (String) classNameField.get(target);
        assertEquals("com.example.Foo", resultingClassName);
    }
}
