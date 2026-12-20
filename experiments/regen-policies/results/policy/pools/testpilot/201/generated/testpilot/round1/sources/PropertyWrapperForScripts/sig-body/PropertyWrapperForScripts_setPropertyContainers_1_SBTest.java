package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class PropertyWrapperForScripts_setPropertyContainers_1_SBTest {

    @Test
    public void testSetPropertyContainers() throws Exception {
        // Arrange: create the wrapper and mock property containers
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        PropertyContainer localMock = Mockito.mock(PropertyContainer.class);
        PropertyContainer contextMock = Mockito.mock(PropertyContainer.class);

        // Act: invoke the method under test
        wrapper.setPropertyContainers(localMock, contextMock);

        // Assert: verify that the private fields have been set correctly via reflection
        Field localField = PropertyWrapperForScripts.class.getDeclaredField("local");
        localField.setAccessible(true);
        Field contextField = PropertyWrapperForScripts.class.getDeclaredField("context");
        contextField.setAccessible(true);

        assertSame("The 'local' field should reference the provided local PropertyContainer",
                localMock, localField.get(wrapper));
        assertSame("The 'context' field should reference the provided context PropertyContainer",
                contextMock, contextField.get(wrapper));
    }
}
