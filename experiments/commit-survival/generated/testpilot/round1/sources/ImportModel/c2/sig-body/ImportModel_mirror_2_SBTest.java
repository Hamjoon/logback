package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ImportModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target ImportModel instances
        ImportModel source = new ImportModel();
        ImportModel target = new ImportModel();

        // Use reflection to set the protected 'className' field on the source model
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedClassName = "com.example.MyClass";
        classNameField.set(source, expectedClassName);

        // Ensure the target initially does NOT have the expected value
        assertNull(classNameField.get(target));

        // Act: invoke the mirror method
        target.mirror(source);

        // Assert: the target's className should now match the source's className
        Object actualClassName = classNameField.get(target);
        assertEquals("The className should be copied from source to target via mirror()", 
                     expectedClassName, actualClassName);
    }
}
