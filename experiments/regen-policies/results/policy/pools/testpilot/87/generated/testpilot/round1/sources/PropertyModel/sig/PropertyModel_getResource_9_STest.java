package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModel#getResource()}.
 */
public class PropertyModel_getResource_9_STest {

    @Test
    public void testGetResource() {
        // Create a fresh PropertyModel instance – the default resource should be null.
        PropertyModel model = new PropertyModel();
        assertNull("Resource should be null before it is set", model.getResource());

        // Define a sample resource string and set it on the model.
        String expectedResource = "classpath:my-config.xml";
        model.setResource(expectedResource);

        // Verify that getResource returns exactly the value that was set.
        assertEquals("getResource should return the value set via setResource",
                     expectedResource, model.getResource());

        // Additionally, use a Hamcrest matcher to demonstrate alternative assertion style.
        assertThat("Hamcrest matcher should also confirm the resource value",
                   model.getResource(), Matchers.is(expectedResource));
    }
}
