package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.Attributes;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link StartEvent#getAttributes()}.
 */
public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() {
        // Arrange: create mocks for the dependencies required by StartEvent
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Act: instantiate the StartEvent with the mocked attributes
        StartEvent startEvent = new StartEvent(mockElementPath, mockAttributes);

        // Assert: the getter must return the exact same Attributes instance that was supplied
        assertSame("StartEvent#getAttributes() should return the Attributes instance passed to the constructor",
                mockAttributes, startEvent.getAttributes());
    }
}
