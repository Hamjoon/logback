package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a model and populate all fields
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("com.example.MyClass");
        model.setTag("myTag");
        model.setBodyText("some body text");

        // Act: invoke toString()
        String actual = model.toString();

        // Assert: verify the string representation matches the expected format
        String expected = "NamedComponentModel [name=myName, className=com.example.MyClass, tag=myTag, bodyText=some body text]";
        assertEquals(expected, actual);
    }
}
