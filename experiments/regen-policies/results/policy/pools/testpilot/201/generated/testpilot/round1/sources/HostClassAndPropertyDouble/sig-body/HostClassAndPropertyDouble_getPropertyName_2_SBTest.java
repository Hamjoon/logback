package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class HostClassAndPropertyDouble_getPropertyName_2_SBTest {

    @Test
    public void testGetPropertyName() {
        // Arrange: create an instance with a known property name
        String expectedPropertyName = "myTestProperty";
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(String.class, expectedPropertyName);

        // Act: retrieve the property name
        String actualPropertyName = instance.getPropertyName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("Property name should match the value passed to the constructor", expectedPropertyName, actualPropertyName);
        // Additional Hamcrest assertion for demonstration
        assertThat(actualPropertyName, Matchers.is(expectedPropertyName));
    }
}
