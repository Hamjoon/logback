package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;

/**
 * Fixed test for {@link StartEvent#getElementPath()}.
 *
 * The original test failed because the {@code StartEvent} constructor requires
 * four arguments (ElementPath, String, Iterator&lt;Attribute&gt;, Location) but
 * only three were supplied. This version supplies appropriate dummy values
 * for the missing parameters using Mockito and standard empty collections.
 */
public class StartEvent_getElementPath_1_STest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a mock ElementPath
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        // Mock a Location (required by the constructor)
        Location mockLocation = Mockito.mock(Location.class);
        // Use an empty iterator for the Attribute list
        Iterator<Attribute> emptyAttributes = Collections.emptyIterator();

        // Act: instantiate StartEvent with the mock path and dummy arguments
        StartEvent event = new StartEvent(mockPath, "dummyElement", emptyAttributes, mockLocation);

        // Assert: the returned ElementPath is the same instance that was supplied
        assertThat(event.getElementPath(), Matchers.sameInstance(mockPath));
        // Additional sanity check: the result is not null
        assertNotNull(event.getElementPath());
    }
}
