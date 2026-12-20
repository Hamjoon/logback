package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NamedComponentModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Create a fresh instance
        NamedComponentModel model = new NamedComponentModel();

        // By default the name should be null
        assertNull("Default name should be null", model.getName());

        // Set a regular name and verify it is returned correctly
        String expectedName = "myComponent";
        model.setName(expectedName);
        assertEquals("Name should be set correctly", expectedName, model.getName());

        // Set an empty string and verify the getter reflects it
        model.setName("");
        assertEquals("Name should handle empty string", "", model.getName());
    }
}
