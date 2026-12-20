package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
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
        model.setBodyText("myBody");

        // Act: obtain the string representation
        String actual = model.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "NamedComponentModel [name=myName, className=myClass, tag=myTag, bodyText=myBody]";
        assertEquals("toString() should return the expected formatted string", expected, actual);
    }
}
