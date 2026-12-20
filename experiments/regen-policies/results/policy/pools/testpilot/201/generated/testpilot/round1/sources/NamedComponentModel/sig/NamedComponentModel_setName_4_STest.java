package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NamedComponentModel#setName(String)}.
 */
public class NamedComponentModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of the model.
        NamedComponentModel model = new NamedComponentModel();

        // Act & Assert: set a regular name and verify it is stored correctly.
        String firstName = "myComponent";
        model.setName(firstName);
        assertEquals("The name should be set to the value provided", firstName, model.getName());

        // Act & Assert: set a different name and verify the change.
        String secondName = "anotherComponent";
        model.setName(secondName);
        assertEquals("The name should be updated to the new value", secondName, model.getName());

        // Act & Assert: set the name to null and verify that the getter returns null.
        // (The contract of NamedComponentModel does not forbid null, so we test the current behaviour.)
        model.setName(null);
        assertNull("The name should be null after setting null", model.getName());
    }
}
