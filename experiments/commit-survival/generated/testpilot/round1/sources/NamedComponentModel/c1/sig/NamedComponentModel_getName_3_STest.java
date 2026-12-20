package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Verify default state (no name set)
        NamedComponentModel defaultModel = new NamedComponentModel();
        assertNull("Name should be null when not set", defaultModel.getName());

        // Set a name and verify the getter returns the same value
        NamedComponentModel model = new NamedComponentModel();
        String expectedName = "myComponent";
        model.setName(expectedName);
        assertEquals("Getter should return the name that was set", expectedName, model.getName());
    }
}
