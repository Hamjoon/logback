package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a model and give it a distinct name
        NamedComponentModel model = new NamedComponentModel();
        // The NamedComponentModel class provides a setter for the name; if it does not,
        // reflection could be used, but the typical API includes setName(String).
        model.setName("myTestComponent");

        // Act: obtain the string representation
        String result = model.toString();

        // Assert: the result should contain the name we set.
        // Using Hamcrest matcher for a clear failure message.
        assertThat("toString() should include the component name",
                result, Matchers.containsString("myTestComponent"));
    }
}
