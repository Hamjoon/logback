package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setResource_8_SBTest {

    @Test
    public void testSetResource() {
        // Arrange
        IncludeModel model = new IncludeModel();
        String expectedResource = "classpath:my-config.xml";

        // Act
        model.setResource(expectedResource);

        // Assert
        assertEquals("The resource should be set correctly", expectedResource, model.getResource());

        // Act with null to verify that the setter can handle null values
        model.setResource(null);

        // Assert
        assertNull("The resource should be null after setting null", model.getResource());
    }
}
