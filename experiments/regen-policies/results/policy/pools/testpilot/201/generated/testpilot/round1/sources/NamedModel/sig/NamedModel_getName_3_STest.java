package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Create an instance of NamedModel (concrete class)
        NamedModel model = new NamedModel();

        // Initially the name should be null
        assertNull("Name should be null before it is set", model.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myLogger";
        model.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, model.getName());

        // Change the name to another value and verify again
        String anotherName = "anotherLogger";
        model.setName(anotherName);
        assertEquals("getName should reflect the most recent name set", anotherName, model.getName());
    }
}
