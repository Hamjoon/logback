package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_p_4_STest {

    @Test
    public void testP() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock PropertyContainer that returns a known value
        // -----------------------------------------------------------------
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("expectedValue");
        // For any other key the mock will return null (default behaviour)

        // -----------------------------------------------------------------
        // Act – instantiate the class under test and inject the mock via reflection
        // -----------------------------------------------------------------
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // Find the (private) field that holds the PropertyContainer instance.
        Field pcField = null;
        for (Field f : PropertyWrapperForScripts.class.getDeclaredFields()) {
            if (PropertyContainer.class.isAssignableFrom(f.getType())) {
                pcField = f;
                break;
            }
        }
        assertNotNull("Unable to locate PropertyContainer field in PropertyWrapperForScripts", pcField);
        pcField.setAccessible(true);
        pcField.set(wrapper, mockContainer);

        // -----------------------------------------------------------------
        // Assert – normal lookup
        // -----------------------------------------------------------------
        assertEquals("expectedValue", wrapper.p("existingKey"));

        // -----------------------------------------------------------------
        // Assert – unknown key should yield an empty string (delegated to the mock returns null,
        // which the wrapper converts to an empty string)
        // -----------------------------------------------------------------
        assertEquals("", wrapper.p("unknownKey"));

        // -----------------------------------------------------------------
        // Assert – when the internal PropertyContainer is not set, p() returns an empty string
        // -----------------------------------------------------------------
        PropertyWrapperForScripts wrapperWithoutPc = new PropertyWrapperForScripts();
        // Ensure the field is cleared (it may already be null, but we set it explicitly)
        if (pcField != null) {
            pcField.set(wrapperWithoutPc, null);
        }
        assertEquals("", wrapperWithoutPc.p("anyKey"));
    }
}
