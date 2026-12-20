package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 */
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_SBTest {

    @Test
    public void testGetPropertyValue() {
        // Arrange: create a mock Context (the implementation does not use it directly)
        Context mockContext = Mockito.mock(Context.class);
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);

        // Act: obtain the property value from the definer
        String actual = definer.getPropertyValue();

        // Compute the expected value using the same utility class
        String expected = new NetworkAddressUtil(mockContext).safelyGetCanonicalLocalHostName();

        // Assert: the definer delegates correctly to NetworkAddressUtil
        assertNotNull("Property value must not be null", actual);
        assertFalse("Property value must not be empty", actual.isEmpty());
        assertEquals("Property value should match the utility's result", expected, actual);
    }
}
