package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        // Arrange: create a fresh ComponentModel instance
        ComponentModel model = new ComponentModel();

        // Act: set a fully‑qualified class name
        String expectedClassName = "com.example.MyClass";
        model.setClassName(expectedClassName);

        // Assert: the getter should return the same value that was set
        assertEquals("The className should be stored and returned unchanged",
                     expectedClassName, model.getClassName());
    }
}
