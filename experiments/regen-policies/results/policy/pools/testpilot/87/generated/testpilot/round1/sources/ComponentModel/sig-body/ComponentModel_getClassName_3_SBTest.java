package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() {
        // Arrange: create a ComponentModel and assign a class name
        ComponentModel component = new ComponentModel();
        String expectedClassName = "com.example.MyComponent";

        // The ComponentModel API provides a setter for the class name.
        // If the setter does not exist, this line will cause a compilation error,
        // indicating that the test needs to be adapted to the actual API.
        component.setClassName(expectedClassName);

        // Act: retrieve the class name via the getter under test
        String actualClassName = component.getClassName();

        // Assert: the getter should return the exact value that was set
        assertEquals("The class name returned by getClassName() should match the value set via setClassName()", 
                     expectedClassName, actualClassName);
    }
}
