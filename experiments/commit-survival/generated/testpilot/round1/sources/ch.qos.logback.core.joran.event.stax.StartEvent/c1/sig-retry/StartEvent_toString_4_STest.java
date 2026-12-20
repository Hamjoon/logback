package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Locator;
import java.util.Collections;
import java.util.Iterator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class StartEvent_toString_4_STest {

    @Test
    public void testToString() {
        // Mock the collaborators required by StartEvent
        ElementPath mockElementPath = mock(ElementPath.class);
        Locator mockLocator = mock(Locator.class);

        // Create a single Attribute instance that the StartEvent will receive
        Attribute attr = new Attribute("attr", "value");
        Iterator<Attribute> attrIterator = Collections.singletonList(attr).iterator();

        // Create the StartEvent instance under test
        StartEvent startEvent = new StartEvent(mockElementPath, "myElement", attrIterator, mockLocator);

        // Invoke toString()
        String result = startEvent.toString();

        // Verify that the string representation contains the element name and the attribute
        assertThat(result, allOf(
                containsString("myElement"),
                containsString("attr"),
                containsString("value")
        ));
    }
}
