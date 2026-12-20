package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#p(String)}.
 *
 * The original test tried to inject a mock {@link PropertyContainer}
 * via reflection on a field named {@code propertyContainer}.  In the
 * current Logback implementation that field does not exist (it is
 * encapsulated and a setter is provided instead), which caused a
 * {@code NoSuchFieldException}.  The test is therefore rewritten to
 * use the public {@code setPropertyContainer} method to inject the
 * mock, eliminating the need for reflection.
 */
public class PropertyWrapperForScripts_p_4_STest {

    @Test
    public void testP() {
        // Arrange: create a mock PropertyContainer
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty("existingKey")).thenReturn("existingValue");
        Mockito.when(mockContainer.getProperty("nullKey")).thenReturn(null);

        // Create the wrapper instance and inject the mock via the public setter
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainer(mockContainer);

        // Act & Assert: existing key should return the delegated value
        String resultExisting = wrapper.p("existingKey");
        assertEquals("existingValue", resultExisting);

        // Act & Assert: missing key should return null (no NPE)
        String resultMissing = wrapper.p("nullKey");
        assertNull(resultMissing);
    }
}
