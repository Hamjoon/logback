package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Unit test for {@link StartEvent#getAttributes()}.
 */
public class StartEvent_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange: create mocks for the dependencies required by StartEvent
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: instantiate the StartEvent with the mocked objects
        StartEvent startEvent = new StartEvent(mockPath, mockAttributes);

        // Assert: the returned Attributes instance should be the same one supplied to the constructor
        assertSame(
                "StartEvent#getAttributes() should return the exact Attributes instance passed to the constructor",
                mockAttributes,
                startEvent.getAttributes()
        );

        // Additional sanity check: the method should never return null in this scenario
        assertNotNull("Attributes should not be null", startEvent.getAttributes());
    }
}
