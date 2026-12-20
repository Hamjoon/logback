package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#setFile(String)}.
 */
public class PropertyModel_setFile_8_STest {

    @Test
    public void testSetFile() {
        // Arrange
        PropertyModel model = new PropertyModel();

        // Act & Assert 1: set a non‑null file path
        String filePath = "config/logback-test.xml";
        model.setFile(filePath);
        assertThat("The file path should be stored correctly", model.getFile(),
                Matchers.is(filePath));

        // Act & Assert 2: set a null value (should clear the field)
        model.setFile(null);
        assertNull("Setting a null file should result in a null field", model.getFile());
    }
}
