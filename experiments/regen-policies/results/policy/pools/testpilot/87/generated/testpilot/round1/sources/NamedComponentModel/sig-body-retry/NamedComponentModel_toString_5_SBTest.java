package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a model and populate all fields
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        // The correct setter for the body text is setBody, not setBodyText
        model.setBody("myBody");

        // Act: obtain the string representation
        String actual = model.toString();

        // Assert: verify that the format matches the implementation contract
        String expected = "NamedComponentModel [name=myName, className=myClass, tag=myTag, body=myBody]";
        assertEquals(expected, actual);
    }
}
