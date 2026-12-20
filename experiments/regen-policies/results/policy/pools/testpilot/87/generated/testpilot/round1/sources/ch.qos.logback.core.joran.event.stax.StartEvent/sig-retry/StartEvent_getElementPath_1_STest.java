package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.xml.sax.Attributes;

import javax.xml.stream.events.Attribute;
import java.util.Iterator;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StartEvent#getElementPath()}.
 */
public class StartEvent_getElementPath_1_STest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a fresh ElementPath instance and mock the remaining constructor arguments.
        ElementPath expectedPath = new ElementPath();
        String elementName = "sampleElement";

        // The constructor expects an Iterator<Attribute> and a Location, not an org.xml.sax.Attributes.
        @SuppressWarnings("unchecked")
        Iterator<Attribute> attrsIterator = mock(Iterator.class);
        Location location = mock(Location.class);

        // Act: construct the StartEvent with the prepared objects.
        StartEvent startEvent = new StartEvent(expectedPath, elementName, attrsIterator, location);

        // Assert: the returned path must be the same instance that was supplied.
        ElementPath actualPath = startEvent.getElementPath();
        assertNotNull("ElementPath should never be null", actualPath);
        assertSame(
                "getElementPath() must return the exact instance passed to the constructor",
                expectedPath,
                actualPath);
    }
}
