package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyWrapperForScripts_isNull_2_STest {

    @Test
    public void testIsNull() {
        // Arrange: create a mock PropertyContainer
        PropertyContainer mockParent = mock(PropertyContainer.class);
        // Define behavior: key "missing" returns null, key "present" returns a non‑null value
        when(mockParent.getProperty("missing")).thenReturn(null);
        when(mockParent.getProperty("present")).thenReturn("someValue");
        // Also test an empty string value – according to the typical implementation,
        // isNull should return false because the value is not null (it is an empty string)
        when(mockParent.getProperty("empty")).thenReturn("");

        // Create the wrapper that delegates to the mock parent
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        // The wrapper expects its parent to be set via the setter
        wrapper.setParent(mockParent);

        // Act & Assert
        assertTrue("isNull should return true for a missing property", wrapper.isNull("missing"));
        assertFalse("isNull should return false for a present property", wrapper.isNull("present"));
        assertFalse("isNull should return false for an empty‑string property", wrapper.isNull("empty"));
    }
}
