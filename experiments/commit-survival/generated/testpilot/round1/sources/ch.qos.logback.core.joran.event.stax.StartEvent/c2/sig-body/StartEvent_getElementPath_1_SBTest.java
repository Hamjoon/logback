package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link StartEvent#getElementPath()}.
 */
public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Arrange: create a mock ElementPath and a StartEvent that uses it.
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        // The constructor of StartEvent in Logback is:
        // public StartEvent(ElementPath elementPath, String name, Attributes attributes)
        // We can safely pass a dummy name and a null Attributes instance.
        StartEvent event = new StartEvent(mockPath, "dummyElement", (Attributes) null);

        // Act: retrieve the element path from the event.
        ElementPath returnedPath = event.getElementPath();

        // Assert: the returned path must be the exact same instance that was supplied.
        assertSame("StartEvent#getElementPath should return the ElementPath supplied at construction",
                mockPath, returnedPath);
    }
}
