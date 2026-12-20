package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PropertyWrapperForScripts_setPropertyContainers_1_SBTest {

    @Test
    public void testSetPropertyContainers() throws Exception {
        // Arrange: create the wrapper and mock property containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        PropertyContainer localMock = Mockito.mock(PropertyContainer.class);
        PropertyContainer contextMock = Mockito.mock(PropertyContainer.class);

        // Act: set the property containers
        wrapper.setPropertyContainers(localMock, contextMock);

        // Assert: the private fields 'local' and 'context' should now reference the mocks
        java.lang.reflect.Field localField = PropertyWrapperForScripts.class.getDeclaredField("local");
        java.lang.reflect.Field contextField = PropertyWrapperForScripts.class.getDeclaredField("context");
        localField.setAccessible(true);
        contextField.setAccessible(true);

        assertSame("The 'local' field should be set to the provided local PropertyContainer",
                localMock, localField.get(wrapper));
        assertSame("The 'context' field should be set to the provided context PropertyContainer",
                contextMock, contextField.get(wrapper));

        // Act again: set both containers to null
        wrapper.setPropertyContainers(null, null);

        // Assert: the fields should now be null
        assertNull("The 'local' field should be null after setting null", localField.get(wrapper));
        assertNull("The 'context' field should be null after setting null", contextField.get(wrapper));
    }
}
