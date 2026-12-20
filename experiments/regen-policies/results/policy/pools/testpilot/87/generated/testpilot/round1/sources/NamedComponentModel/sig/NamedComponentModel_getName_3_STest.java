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
        // Create a fresh instance – the default name should be null.
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Default name must be null", model.getName());

        // Set a concrete name and verify the getter returns it.
        String firstName = "myComponent";
        model.setName(firstName);
        assertEquals("Getter should return the name that was set", firstName, model.getName());

        // Change the name again to ensure the getter reflects updates.
        String secondName = "newName";
        model.setName(secondName);
        assertThat("Getter should reflect the latest name", model.getName(), Matchers.is(secondName));
    }
}
