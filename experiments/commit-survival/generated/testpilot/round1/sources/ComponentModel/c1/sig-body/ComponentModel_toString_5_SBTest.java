package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ComponentModel and populate its fields
        ComponentModel component = new ComponentModel();
        component.setTag("myTag");
        component.setClassName("my.Class");
        component.setBodyText("some body");

        // Act: invoke toString()
        String result = component.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ComponentModel [tag=myTag, className=my.Class, bodyText=some body]";
        assertEquals("ComponentModel#toString() should return the expected formatted string", expected, result);
    }
}
