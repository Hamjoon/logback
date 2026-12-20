package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedModel#setName(String)}.
 */
public class NamedModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of NamedModel
        NamedModel model = new NamedModel();

        // Act & Assert: set a non‑null name and verify it is stored correctly
        String firstName = "myLogger";
        model.setName(firstName);
        assertEquals("The name should be set to the value provided", firstName, model.getName());

        // Act & Assert: set a second name (different value) and verify the update
        String secondName = "anotherLogger";
        model.setName(secondName);
        assertEquals("The name should be updated to the new value", secondName, model.getName());

        // Act & Assert: set the name to null and verify that the getter returns null
        model.setName(null);
        assertNull("The name should be null after setting null", model.getName());

        // Additionally, demonstrate Hamcrest usage (optional but allowed)
        model.setName("hamcrestTest");
        assertThat("Hamcrest matcher should confirm the name", model.getName(), Matchers.is("hamcrestTest"));
    }
}
