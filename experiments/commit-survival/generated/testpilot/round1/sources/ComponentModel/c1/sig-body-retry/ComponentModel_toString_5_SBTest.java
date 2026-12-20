package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ComponentModel and populate its fields
        ComponentModel component = new ComponentModel();
        component.setTag("myTag");
        component.setClassName("my.Class");
        // The ComponentModel class does not expose a setBodyText method;
        // the correct mutator for the body content is setBody(String).
        component.setBody("some body");

        // Act: invoke toString()
        String result = component.toString();

        // Assert: verify the format matches the implementation contract.
        // The toString implementation prints the body field under the name "body".
        String expected = "ComponentModel [tag=myTag, className=my.Class, body=some body]";
        assertEquals(
                "ComponentModel#toString() should return the expected formatted string",
                expected,
                result);
    }
}
