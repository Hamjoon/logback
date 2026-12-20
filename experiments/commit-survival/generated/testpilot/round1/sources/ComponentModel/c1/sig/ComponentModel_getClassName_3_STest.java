package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ComponentModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Create a fresh ComponentModel instance
        ComponentModel model = new ComponentModel();

        // Verify the default value is null
        assertNull("Default className should be null", model.getClassName());

        // Set a concrete class name and verify the getter returns it
        String expectedClassName = "com.example.MyComponent";
        model.setClassName(expectedClassName);
        assertEquals("Getter should return the class name that was set", expectedClassName, model.getClassName());

        // Reset to null and verify again
        model.setClassName(null);
        assertNull("Getter should return null after resetting the class name", model.getClassName());
    }
}
