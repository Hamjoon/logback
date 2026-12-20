package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedComponentModel#setName(String)}.
 */
public class NamedComponentModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh model instance
        NamedComponentModel model = new NamedComponentModel();

        // Act & Assert: set a regular name and verify it is stored correctly
        String regularName = "myComponent";
        model.setName(regularName);
        assertEquals("The name should be set to the value provided", regularName, model.getName());

        // Act & Assert: set an empty string and verify it is stored as‑is
        String emptyName = "";
        model.setName(emptyName);
        assertEquals("The name should accept an empty string", emptyName, model.getName());

        // Act & Assert: set a null value and verify the getter returns null
        model.setName(null);
        assertNull("The name should be null after setting null", model.getName());

        // Additional verification using Hamcrest for completeness
        model.setName("hamcrestTest");
        assertThat("Hamcrest matcher should confirm the name", model.getName(), Matchers.is("hamcrestTest"));
    }
}
