package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_toString_5_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a model and populate the fields that are available
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        // The original test tried to call setBodyText(String) which does not exist.
        // We simply omit setting the body text and verify the parts that are
        // guaranteed to be present in the string representation.

        // Act: obtain the string representation
        String actual = model.toString();

        // Assert: verify that the representation contains the expected fragments
        assertTrue("toString() should contain the name", actual.contains("name=myName"));
        assertTrue("toString() should contain the className", actual.contains("className=myClass"));
        assertTrue("toString() should contain the tag", actual.contains("tag=myTag"));
    }
}
