package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_property_5_SBTest {

    @Test
    public void testProperty() throws Exception {
        // Arrange – create mock PropertyContainers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Stub the containers: local knows "existingKey", context knows nothing
        Mockito.when(local.getProperty("existingKey")).thenReturn("localValue");
        Mockito.when(local.getProperty("missingKey")).thenReturn(null);
        Mockito.when(context.getProperty(Mockito.anyString())).thenReturn(null);

        // Create the wrapper with the default constructor
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Inject the mocked containers via reflection (the fields are package‑private in Logback)
        Field localField = PropertyWrapperForScripts.class.getDeclaredField("localPropertyContainer");
        localField.setAccessible(true);
        localField.set(wrapper, local);

        Field contextField = PropertyWrapperForScripts.class.getDeclaredField("contextPropertyContainer");
        contextField.setAccessible(true);
        contextField.set(wrapper, context);

        // Act & Assert – key present in local container
        String resultExisting = wrapper.property("existingKey");
        assertEquals("localValue", resultExisting);

        // Act & Assert – key absent from both containers should yield empty string
        String resultMissing = wrapper.property("missingKey");
        assertEquals(OptionHelper.toString(null), resultMissing); // empty string
    }
}
