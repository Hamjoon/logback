package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NamedModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Create a fresh instance
        NamedModel model = new NamedModel();

        // Initially the name should be null
        assertNull("Initial name should be null", model.getName());

        // Set a non‑null name and verify
        String firstName = "firstName";
        model.setName(firstName);
        assertEquals("Name should be set to firstName", firstName, model.getName());

        // Change the name to a different value and verify with Hamcrest
        String secondName = "secondName";
        model.setName(secondName);
        assertThat("Name should be updated to secondName", model.getName(), Matchers.is(secondName));

        // Finally set the name to null and verify that the getter returns null
        model.setName(null);
        assertThat("Name should be null after setting null", model.getName(), Matchers.nullValue());
    }
}
