package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_getName_3_SBTest {

    @Test
    public void testGetName() {
        // Create a concrete instance of NamedModel (it may be abstract, so we use an anonymous subclass)
        NamedModel model = new NamedModel() {};

        // Set a name and verify that getName() returns the same value
        String expectedName = "testName";
        model.setName(expectedName);
        assertEquals("The name returned by getName() should match the value set via setName()", 
                     expectedName, model.getName());

        // Also verify the default state (no name set) returns null
        NamedModel emptyModel = new NamedModel() {};
        assertNull("When no name is set, getName() should return null", emptyModel.getName());
    }
}
