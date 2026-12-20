package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 */
public class OptionHelper_substVars_6_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Mock the two PropertyContainer instances
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // Set up properties:
        // pc0 provides "name" and "foo"
        Mockito.when(pc0.getProperty("name")).thenReturn("Alice");
        Mockito.when(pc0.getProperty("foo")).thenReturn("bar");
        // pc1 provides "greeting" and "baz"
        Mockito.when(pc1.getProperty("greeting")).thenReturn("Hi");
        Mockito.when(pc1.getProperty("baz")).thenReturn("qux");

        // 1. Simple substitution from the first container
        String simple = OptionHelper.substVars("Hello ${name}!", pc0, pc1);
        assertEquals("Hello Alice!", simple);

        // 2. Fallback to the second container when the first does not contain the key
        String fallback = OptionHelper.substVars("${greeting}, ${name}!", pc0, pc1);
        assertEquals("Hi, Alice!", fallback);

        // 3. Use default value when the variable is not defined in either container
        String withDefault = OptionHelper.substVars("Value is ${missing:-defaultValue}", pc0, pc1);
        assertEquals("Value is defaultValue", withDefault);

        // 4. Verify that an undefined variable without a default is left unchanged
        // (Current Logback implementation does not throw ScanException for this case)
        String unchanged = OptionHelper.substVars("This will fail: ${missing}", pc0, pc1);
        assertEquals("This will fail: ${missing}", unchanged);

        // 5. Verify that a variable defined in the second container is used when the first returns null
        String secondOnly = OptionHelper.substVars("Second only: ${baz}", pc0, pc1);
        assertEquals("Second only: qux", secondOnly);
    }
}
