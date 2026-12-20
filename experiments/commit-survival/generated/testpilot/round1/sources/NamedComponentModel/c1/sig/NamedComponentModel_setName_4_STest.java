package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link NamedComponentModel#setName(String)}.
 */
public class NamedComponentModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of the model
        NamedComponentModel model = new NamedComponentModel();

        // Act & Assert: set a regular non‑null name and verify it is stored correctly
        String expectedName = "myComponent";
        model.setName(expectedName);
        assertEquals("The name should be set to the value provided", expectedName, model.getName());

        // Act & Assert: set the name to null and verify the getter reflects the change
        model.setName(null);
        assertNull("The name should be null after setting it to null", model.getName());

        // Act & Assert: set an empty string and verify it is stored as‑is
        String emptyName = "";
        model.setName(emptyName);
        assertEquals("The name should accept an empty string", emptyName, model.getName());
    }
}
