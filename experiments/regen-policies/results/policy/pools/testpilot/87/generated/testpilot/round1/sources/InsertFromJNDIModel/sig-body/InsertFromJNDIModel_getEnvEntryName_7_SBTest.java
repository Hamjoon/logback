package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link InsertFromJNDIModel#getEnvEntryName()}.
 * The test verifies that the getter returns the value stored in the
 * {@code envEntryName} field, regardless of how the field is populated.
 */
public class InsertFromJNDIModel_getEnvEntryName_7_SBTest {

    @Test
    public void testGetEnvEntryName() throws Exception {
        // Arrange: create the model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Use reflection to set the private field 'envEntryName' to a known value.
        // This avoids dependence on any public setter that may not exist.
        String expected = "myEnvEntry";
        Field field = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        field.setAccessible(true);
        field.set(model, expected);

        // Act: retrieve the value via the getter
        String actual = model.getEnvEntryName();

        // Assert: the getter should return the value we set
        assertEquals("The envEntryName returned by getEnvEntryName() should match the value set via reflection.",
                     expected, actual);
    }
}
