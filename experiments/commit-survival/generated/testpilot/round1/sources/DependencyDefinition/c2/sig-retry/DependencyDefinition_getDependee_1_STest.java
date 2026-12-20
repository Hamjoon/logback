package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DependencyDefinition#getDependee()}.
 */
public class DependencyDefinition_getDependee_1_STest {

    @Test
    public void testGetDependee() throws Exception {
        // Create a minimal Model implementation required by the constructor.
        Model dummyModel = new Model() {
            // No additional behavior needed for this test.
        };

        // Instantiate DependencyDefinition with the required constructor arguments.
        DependencyDefinition dd = new DependencyDefinition(dummyModel, "dummyDependeeName");

        // By default the dependee should be null.
        assertNull("Dependee should be null before it is set", dd.getDependee());

        // Use reflection to set the private field 'dependee' to a known value.
        String expectedDependee = "myDependee";
        Field field = DependencyDefinition.class.getDeclaredField("dependee");
        field.setAccessible(true);
        field.set(dd, expectedDependee);

        // Verify that getDependee returns the value we injected.
        assertEquals("Dependee should match the value set via reflection",
                     expectedDependee, dd.getDependee());
    }
}
