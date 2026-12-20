package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;

public class HostClassAndPropertyDouble_getPropertyName_2_SBTest {

    @Test
    public void testGetPropertyName() {
        // Arrange: create an instance with a known property name
        String expectedPropertyName = "myTestProperty";
        HostClassAndPropertyDouble hostClassAndPropertyDouble =
                new HostClassAndPropertyDouble(String.class, expectedPropertyName);

        // Act: retrieve the property name via the method under test
        String actualPropertyName = hostClassAndPropertyDouble.getPropertyName();

        // Assert: the returned value must match the one supplied at construction
        assertEquals("The property name returned by getPropertyName() should match the constructor argument",
                     expectedPropertyName, actualPropertyName);
    }
}
