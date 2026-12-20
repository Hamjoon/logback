package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StartEvent#getElementPath()}.
 */
public class StartEvent_getElementPath_1_STest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a fresh ElementPath instance and a mock Attributes object.
        ElementPath expectedPath = new ElementPath();
        String elementName = "sampleElement";
        Attributes attrs = mock(Attributes.class);

        // Act: construct the StartEvent with the prepared objects.
        StartEvent startEvent = new StartEvent(expectedPath, elementName, attrs);

        // Assert: the returned path must be the same instance that was supplied.
        ElementPath actualPath = startEvent.getElementPath();
        assertNotNull("ElementPath should never be null", actualPath);
        assertSame("getElementPath() must return the exact instance passed to the constructor",
                expectedPath, actualPath);
    }
}
