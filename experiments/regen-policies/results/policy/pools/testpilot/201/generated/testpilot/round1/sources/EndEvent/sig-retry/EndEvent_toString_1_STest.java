package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a Locator with known line/column numbers
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(42);
        locator.setColumnNumber(7);

        // EndEvent constructor expects: elementName, namespaceURI, prefix, Locator
        EndEvent event = new EndEvent("myElement", "", "", locator);

        // Act: obtain its string representation
        String result = event.toString();

        // Assert: the string must contain the element name and the line/column numbers
        assertThat(result, allOf(
                containsString("myElement"),
                containsString("42"),
                containsString("7")
        ));
    }
}
