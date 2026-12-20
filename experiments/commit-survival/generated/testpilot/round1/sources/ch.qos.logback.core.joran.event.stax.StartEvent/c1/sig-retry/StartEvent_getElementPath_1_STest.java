package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import java.util.Collections;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link StartEvent#getElementPath()}.
 */
public class StartEvent_getElementPath_1_STest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a mock ElementPath and a StartEvent instance.
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        String dummyLocalName = "dummyElement";

        // The constructor requires an Iterator<Attribute> and a Location.
        // We can safely pass an empty iterator and a null location for this test.
        Iterator<Attribute> emptyAttributes = Collections.emptyIterator();
        Location location = null; // location is not used in this test

        StartEvent event = new StartEvent(mockPath, dummyLocalName, emptyAttributes, location);

        // Act: retrieve the element path from the event.
        ElementPath returnedPath = event.getElementPath();

        // Assert: the returned path should be the same instance that was supplied.
        assertSame(
                "The returned ElementPath should be the same instance passed to the constructor",
                mockPath,
                returnedPath
        );
        // Additionally, ensure it is not null.
        assertNotNull("The returned ElementPath should not be null", returnedPath);
    }
}
