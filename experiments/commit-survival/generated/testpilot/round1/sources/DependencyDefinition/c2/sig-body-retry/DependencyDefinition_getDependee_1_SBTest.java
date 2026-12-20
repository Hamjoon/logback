package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link DependencyDefinition#getDependee()}.
 * The test creates a {@code DependencyDefinition} instance, injects a value
 * into the private {@code dependee} field via reflection and verifies that
 * {@code getDependee()} returns the injected value.
 */
public class DependencyDefinition_getDependee_1_SBTest {

    @Test
    public void testGetDependee() throws Exception {
        // Arrange: create an instance using the required constructor
        // The Model argument is not needed for this test, so we pass null.
        DependencyDefinition dd = new DependencyDefinition(null, "dummyName");

        // Use reflection to set the private field 'dependee'
        Field dependeeField = DependencyDefinition.class.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        String expected = "myDependee";
        dependeeField.set(dd, expected);

        // Act: retrieve the value via the public getter
        String actual = dd.getDependee();

        // Assert: the getter should return the value we injected
        assertEquals("The getDependee() method should return the value set in the private field",
                     expected, actual);
    }
}
