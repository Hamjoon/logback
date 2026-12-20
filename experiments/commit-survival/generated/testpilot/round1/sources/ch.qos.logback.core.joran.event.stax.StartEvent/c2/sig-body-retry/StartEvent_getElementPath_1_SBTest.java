package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.xml.stream.Location;
import javax.xml.stream.events.Attribute;
import java.util.Iterator;

/**
 * Tests for {@link StartEvent#getElementPath()}.
 */
public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a mock ElementPath and a StartEvent that uses it.
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        @SuppressWarnings("unchecked")
        Iterator<Attribute> mockAttributes = (Iterator<Attribute>) Mockito.mock(Iterator.class);
        Location mockLocation = Mockito.mock(Location.class);

        // The constructor of StartEvent in Logback is:
        // public StartEvent(ElementPath elementPath, String name,
        //                   Iterator<Attribute> attributes, Location location)
        StartEvent event = new StartEvent(mockPath, "dummyElement", mockAttributes, mockLocation);

        // Act: retrieve the element path from the event.
        ElementPath returnedPath = event.getElementPath();

        // Assert: the returned path must be the exact same instance that was supplied.
        assertSame(
                "StartEvent#getElementPath should return the ElementPath supplied at construction",
                mockPath,
                returnedPath);
    }
}
