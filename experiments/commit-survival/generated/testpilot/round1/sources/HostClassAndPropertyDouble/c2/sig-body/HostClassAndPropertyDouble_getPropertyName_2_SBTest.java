package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble
// public String getPropertyName()
// public String getPropertyName() {
//         return propertyName;
//     }
public class HostClassAndPropertyDouble_getPropertyName_2_SBTest {

    @Test
    public void testGetPropertyName() {
        // Arrange: create an instance with a known property name
        String expectedPropertyName = "myProperty";
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(Object.class, expectedPropertyName);

        // Act: retrieve the property name via the method under test
        String actualPropertyName = instance.getPropertyName();

        // Assert: the returned value matches the one supplied at construction
        assertEquals("Property name should be the one provided to the constructor",
                     expectedPropertyName, actualPropertyName);
        assertThat(actualPropertyName, Matchers.is(expectedPropertyName));
    }
}
