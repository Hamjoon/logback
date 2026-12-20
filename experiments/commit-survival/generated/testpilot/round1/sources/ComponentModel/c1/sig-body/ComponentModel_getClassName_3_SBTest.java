package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() {
        // Arrange: create a ComponentModel and set a known class name
        ComponentModel component = new ComponentModel();
        String expectedClassName = "com.example.MyComponent";
        component.setClassName(expectedClassName);

        // Act: retrieve the class name via the getter
        String actualClassName = component.getClassName();

        // Assert: the getter should return the value that was set
        assertEquals("The class name returned by getClassName() should match the value set via setClassName()", 
                     expectedClassName, actualClassName);
    }
}
