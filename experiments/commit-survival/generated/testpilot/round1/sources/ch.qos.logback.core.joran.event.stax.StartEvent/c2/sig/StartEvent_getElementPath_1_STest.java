package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StartEvent_getElementPath_1_STest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a mock ElementPath
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        // Act: instantiate StartEvent with the mock path (other constructor arguments can be null)
        StartEvent event = new StartEvent(mockPath, null, null);
        // Assert: the returned ElementPath is the same instance that was supplied
        assertThat(event.getElementPath(), Matchers.sameInstance(mockPath));
        // Additional sanity check: the result is not null
        assertNotNull(event.getElementPath());
    }
}
