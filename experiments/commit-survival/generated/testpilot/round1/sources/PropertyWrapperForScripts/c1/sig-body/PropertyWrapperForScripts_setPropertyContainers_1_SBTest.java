package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_setPropertyContainers_1_SBTest {

    @Test
    public void testSetPropertyContainers() throws Exception {
        // Arrange: create mock PropertyContainer instances
        PropertyContainer localMock = Mockito.mock(PropertyContainer.class);
        PropertyContainer contextMock = Mockito.mock(PropertyContainer.class);

        // Act: invoke the method under test
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(localMock, contextMock);

        // Assert: internal fields 'local' and 'context' must reference the supplied mocks
        Field localField = PropertyWrapperForScripts.class.getDeclaredField("local");
        localField.setAccessible(true);
        Object actualLocal = localField.get(wrapper);
        assertSame("The 'local' field should be set to the provided local PropertyContainer",
                localMock, actualLocal);

        Field contextField = PropertyWrapperForScripts.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(wrapper);
        assertSame("The 'context' field should be set to the provided context PropertyContainer",
                contextMock, actualContext);
    }
}
