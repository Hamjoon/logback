package ch.qos.logback.core.property;

import ch.qos.logback.core.property.CanonicalHostNamePropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 */
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_SBTest {

    @Test
    public void testGetPropertyValue() {
        // Arrange
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();

        // Act
        String hostName = definer.getPropertyValue();

        // Assert
        assertNotNull("The canonical host name must not be null", hostName);
        assertFalse("The canonical host name must not be empty or whitespace only",
                hostName.trim().isEmpty());

        // The host name should consist of typical hostname characters (letters, digits,
        // hyphens, dots). This also guards against unexpected whitespace or control chars.
        assertThat("The canonical host name should match a typical hostname pattern",
                hostName, Matchers.matchesPattern("^[\\w.-]+$"));
    }
}
