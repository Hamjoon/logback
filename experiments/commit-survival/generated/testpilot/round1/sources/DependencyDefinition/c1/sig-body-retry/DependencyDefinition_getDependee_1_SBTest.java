package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DependencyDefinition_getDependee_1_SBTest {

    @Test
    public void testGetDependee() throws Exception {
        // Arrange: create an instance with dummy constructor arguments
        DependencyDefinition dd = new DependencyDefinition(null, null);

        // Inject a known value into the private field
        Field dependeeField = DependencyDefinition.class.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        String expected = "myDependee";
        dependeeField.set(dd, expected);

        // Act: retrieve the value via the getter
        String actual = dd.getDependee();

        // Assert: the getter should return the value we injected
        assertEquals(
                "The getDependee() method should return the value set in the private field",
                expected,
                actual);
    }
}
