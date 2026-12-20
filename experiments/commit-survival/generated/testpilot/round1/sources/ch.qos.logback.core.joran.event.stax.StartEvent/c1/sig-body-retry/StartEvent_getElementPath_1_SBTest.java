package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import java.util.Collections;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StartEvent#getElementPath()}.
 *
 * The original test passed an {@link org.xml.sax.Attributes} instance to the
 * {@code StartEvent} constructor, but the constructor expects an
 * {@code Iterator<Attribute>}.  This version supplies a proper (empty) iterator
 * of {@link Attribute} objects, allowing the test to compile and verify that
 * {@code getElementPath()} returns the exact {@link ElementPath} instance that
 * was supplied to the constructor.
 */
public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Arrange: create mocks for the dependencies required by StartEvent
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        // The constructor expects an Iterator<Attribute>.  An empty iterator is
        // sufficient for this test because the attribute collection is not used.
        @SuppressWarnings("unchecked")
        Iterator<Attribute> emptyAttributes = (Iterator<Attribute>) Collections.emptyIterator();

        String elementName = "sampleElement";
        boolean emptyElement = false;

        // Act: instantiate StartEvent with the mocked ElementPath
        StartEvent startEvent = new StartEvent(mockPath, elementName, emptyAttributes, emptyElement);
        ElementPath returnedPath = startEvent.getElementPath();

        // Assert: the returned ElementPath must be the same instance that was supplied
        assertSame(
                "StartEvent#getElementPath should return the exact ElementPath instance passed to the constructor",
                mockPath,
                returnedPath);
    }
}
