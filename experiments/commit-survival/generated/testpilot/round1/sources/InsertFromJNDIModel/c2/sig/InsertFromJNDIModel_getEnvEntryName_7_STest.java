package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getEnvEntryName_7_STest {

    @Test
    public void testGetEnvEntryName() {
        // Create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // 1. By default the envEntryName should be null (or empty depending on implementation)
        assertNull("envEntryName should be null before it is set", model.getEnvEntryName());

        // 2. Set a known value and verify that the getter returns exactly that value
        String expectedName = "java:comp/env/jdbc/MyDataSource";
        // Assuming a conventional setter exists; if not, this line will cause a compilation error,
        // indicating that the model class needs a setter for the test to compile.
        model.setEnvEntryName(expectedName);

        // Verify the getter returns the value we just set
        assertEquals("envEntryName getter should return the value set via setter",
                     expectedName, model.getEnvEntryName());
    }
}
