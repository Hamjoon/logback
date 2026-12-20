package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // The third argument (attributes) can be null for this test.
        StartEvent event = new StartEvent(mockPath, dummyLocalName, null);

        // Act: retrieve the element path from the event.
        ElementPath returnedPath = event.getElementPath();

        // Assert: the returned path should be the same instance that was supplied.
        assertSame("The returned ElementPath should be the same instance passed to the constructor",
                mockPath, returnedPath);
        // Additionally, ensure it is not null.
        assertNotNull("The returned ElementPath should not be null", returnedPath);
    }
}
