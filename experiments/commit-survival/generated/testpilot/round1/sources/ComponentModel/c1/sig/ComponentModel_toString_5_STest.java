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
        // Arrange: create a ComponentModel and populate a few fields that are
        // known to be part of the string representation.
        ComponentModel component = new ComponentModel();
        component.setName("myAppender");
        component.setClazz("ch.qos.logback.core.ConsoleAppender");

        // Act: obtain the string representation.
        String result = component.toString();

        // Assert: the result should be non‑null and contain the values we set.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the component name and class",
                result,
                Matchers.allOf(
                        Matchers.containsString("myAppender"),
                        Matchers.containsString("ch.qos.logback.core.ConsoleAppender")
                ));
    }
}
