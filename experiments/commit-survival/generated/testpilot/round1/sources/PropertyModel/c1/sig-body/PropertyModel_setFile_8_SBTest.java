package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyModel_setFile_8_SBTest {

    @Test
    public void testSetFile() {
        // Arrange
        PropertyModel model = new PropertyModel();
        String expectedFile = "testFile.txt";

        // Act
        model.setFile(expectedFile);

        // Assert – verify the private field was set correctly via reflection
        try {
            java.lang.reflect.Field fileField = PropertyModel.class.getDeclaredField("file");
            fileField.setAccessible(true);
            Object actualFile = fileField.get(model);
            assertEquals("The file field should be set to the provided value", expectedFile, actualFile);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing the 'file' field: " + e.getMessage());
        }
    }
}
