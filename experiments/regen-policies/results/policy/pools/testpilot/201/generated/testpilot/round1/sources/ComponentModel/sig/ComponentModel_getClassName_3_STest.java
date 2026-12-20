package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // Arrange: create a ComponentModel and set a class name
        ComponentModel model = new ComponentModel();
        String expectedClassName = "ch.qos.logback.core.AppenderBase";
        model.setClassName(expectedClassName);

        // Act: retrieve the class name via the getter
        String actualClassName = model.getClassName();

        // Assert: the getter returns the value that was set
        assertEquals("The class name returned by getClassName() should match the value set via setClassName()", 
                     expectedClassName, actualClassName);

        // Additional check: a newly created ComponentModel without a class name should return null
        ComponentModel emptyModel = new ComponentModel();
        assertNull("A ComponentModel with no class name set should return null from getClassName()", 
                   emptyModel.getClassName());
    }
}
