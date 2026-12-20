package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_getLineNumber_13_STest {

    @Test
    public void testGetLineNumber() {
        // Create a concrete instance of the (possibly abstract) Model class using an anonymous subclass
        Model model = new Model() {};

        // Verify the default line number (Logback's Model defaults to -1 when not set)
        assertEquals("Default line number should be -1", -1, model.getLineNumber());

        // Set a specific line number and verify that the getter returns the same value
        int expectedLineNumber = 123;
        model.setLineNumber(expectedLineNumber);
        assertEquals("Getter should return the line number that was set", expectedLineNumber, model.getLineNumber());
    }
}
