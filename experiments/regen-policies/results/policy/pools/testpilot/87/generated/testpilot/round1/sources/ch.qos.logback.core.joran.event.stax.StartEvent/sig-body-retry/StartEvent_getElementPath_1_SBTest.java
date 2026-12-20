package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Attribute;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;

import static org.junit.Assert.assertSame;

/**
 * Verifies that {@link StartEvent#getElementPath()} returns the exact {@link ElementPath}
 * instance that was supplied to the constructor.
 *
 * The test uses mocks for {@link ElementPath}, {@link Attribute} iterator and {@link Location}
 * because the behaviour of {@code getElementPath()} does not depend on their internal state.
 */
public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Mock the required collaborators
        ElementPath path = Mockito.mock(ElementPath.class);
        Iterator<Attribute> attributeIterator = Collections.emptyIterator();
        Location location = Mockito.mock(Location.class);

        // Create the StartEvent with the mocked objects
        StartEvent event = new StartEvent(path, "appender", attributeIterator, location);

        // Verify that getElementPath returns the same instance supplied at construction
        ElementPath returnedPath = event.getElementPath();
        assertSame(
                "StartEvent#getElementPath should return the same ElementPath instance supplied to the constructor",
                path,
                returnedPath);
    }
}
