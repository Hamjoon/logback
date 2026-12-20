package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ComponentModel#toString()}.
 */
public class ComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a ComponentModel and populate a few fields that are known
        // to be reflected in the toString() output.
        ComponentModel component = new ComponentModel();
        component.setName("myComponent");
        component.setClazz("com.example.MyClass");

        // Act: obtain the string representation.
        String result = component.toString();

        // Assert: the result should not be null or empty.
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty string", result.isEmpty());

        // The string should contain the values we set.
        assertThat("toString() should contain the component name",
                result, Matchers.containsString("myComponent"));
        assertThat("toString() should contain the component class name",
                result, Matchers.containsString("com.example.MyClass"));
    }
}
