package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getEnvEntryName_7_STest {

    @Test
    public void testGetEnvEntryName() {
        // Arrange: create an instance and set a known env entry name
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        String expectedName = "java:comp/env/jdbc/MyDataSource";

        // The model class provides a setter for the env entry name.
        // If the setter does not exist, reflection could be used, but the typical
        // Logback model includes a public setter.
        model.setEnvEntryName(expectedName);

        // Act: retrieve the env entry name via the getter under test
        String actualName = model.getEnvEntryName();

        // Assert: the getter should return the exact value that was set
        assertEquals("The env entry name returned by getEnvEntryName() should match the value set via setEnvEntryName()", 
                     expectedName, actualName);
    }
}
