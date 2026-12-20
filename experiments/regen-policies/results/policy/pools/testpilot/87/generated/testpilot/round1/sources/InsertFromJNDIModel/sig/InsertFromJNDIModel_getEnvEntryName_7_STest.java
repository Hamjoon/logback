package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getEnvEntryName_7_STest {

    @Test
    public void testGetEnvEntryName() {
        // Create a fresh instance and verify the default value is null
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("The default envEntryName should be null", model.getEnvEntryName());

        // Set a concrete envEntryName and verify the getter returns the same value
        String expectedName = "java:comp/env/jdbc/MyDB";
        model.setEnvEntryName(expectedName);
        assertEquals("The envEntryName getter should return the value set via the setter",
                     expectedName, model.getEnvEntryName());
    }
}
