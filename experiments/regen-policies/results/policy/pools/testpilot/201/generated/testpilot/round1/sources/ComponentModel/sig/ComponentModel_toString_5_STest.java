package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ComponentModel#toString()}.
 */
public class ComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a fresh ComponentModel instance
        ComponentModel component = new ComponentModel();

        // Act: obtain its string representation
        String result = component.toString();

        // Assert: the result should never be null
        assertNotNull("ComponentModel.toString() returned null", result);

        // Assert: the result should contain the simple class name,
        // which is a reasonable guarantee that the implementation
        // includes identifying information about the object.
        assertThat("ComponentModel.toString() should contain the class name",
                result, Matchers.containsString("ComponentModel"));
    }
}
