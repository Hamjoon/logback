package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link NamedComponentModel#setName(String)}.
 * <p>
 * The test verifies that the {@code name} property is correctly updated
 * when {@code setName} is invoked. It also checks that the method accepts
 * {@code null} values without throwing an exception.
 * </p>
 */
public class NamedComponentModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of the model
        NamedComponentModel model = new NamedComponentModel();

        // Act & Assert: set a non‑null name and verify it is stored
        String firstName = "myComponent";
        model.setName(firstName);
        // Assuming a public getter exists; if not, reflection could be used.
        assertEquals("The name should be set to the value provided", firstName, model.getName());

        // Act & Assert: change the name to another value
        String secondName = "anotherComponent";
        model.setName(secondName);
        assertEquals("The name should be updated to the new value", secondName, model.getName());

        // Act & Assert: set the name to null – the contract does not forbid it
        model.setName(null);
        assertNull("The name should be null after setting null", model.getName());
    }
}
