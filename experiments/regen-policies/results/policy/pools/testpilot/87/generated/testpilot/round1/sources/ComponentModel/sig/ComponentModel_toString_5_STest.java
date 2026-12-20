package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a fresh instance of ComponentModel.
        ComponentModel component = new ComponentModel();

        // Act: invoke toString twice.
        String first = component.toString();
        String second = component.toString();

        // Assert: the result should never be null.
        assertNotNull("toString() returned null", first);

        // Assert: the string representation should contain the simple class name.
        assertThat("toString() should contain the class name",
                first, Matchers.containsString("ComponentModel"));

        // Assert: repeated calls should be consistent (idempotent).
        assertEquals("toString() should be deterministic", first, second);
    }
}
