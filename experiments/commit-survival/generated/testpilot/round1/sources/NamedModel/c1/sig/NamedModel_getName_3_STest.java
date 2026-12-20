package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Arrange: create a NamedModel instance and assign a name
        NamedModel model = new NamedModel();
        String expectedName = "myLogger";
        model.setName(expectedName);

        // Act: retrieve the name via getName()
        String actualName = model.getName();

        // Assert: the retrieved name matches the one that was set
        assertEquals("The name returned by getName() should match the value set via setName()", 
                     expectedName, actualName);
    }
}
