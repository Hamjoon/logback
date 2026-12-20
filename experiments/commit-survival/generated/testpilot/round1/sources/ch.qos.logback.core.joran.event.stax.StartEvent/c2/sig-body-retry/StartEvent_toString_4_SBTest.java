package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class StartEvent_toString_4_SBTest {

    @Test
    public void testToString_withoutLocationInfo() {
        // The element name we want to appear in the string representation
        String elementName = "myElement";

        // Create the StartEvent – attributes and elementPath are not needed for toString()
        // Pass null for the LocationInfo because the class is not available in the test classpath.
        StartEvent event = new StartEvent(elementName, null, (ElementPath) null, null);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: verify the format matches the implementation contract when location info is absent
        assertEquals("StartEvent(" + elementName + ")", result);
    }
}
