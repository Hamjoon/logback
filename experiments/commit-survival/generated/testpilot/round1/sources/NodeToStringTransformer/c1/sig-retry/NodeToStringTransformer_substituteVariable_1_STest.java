package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}.
 */
public class NodeToStringTransformer_substituteVariable_1_STest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // Mock the two PropertyContainer instances
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 provides "name", pc1 provides "city"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        Mockito.when(pc1.getProperty("city")).thenReturn("Paris");
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);
        // No default for "unknown" – we will test the default‑value syntax instead

        // 1. Simple substitution from the first container
        String input1 = "Hello ${name}!";
        String expected1 = "Hello World!";
        String result1 = NodeToStringTransformer.substituteVariable(input1, pc0, pc1);
        assertEquals("Simple substitution from pc0 failed", expected1, result1);

        // 2. Substitution that falls back to the second container
        String input2 = "City: ${city}";
        String expected2 = "City: Paris";
        String result2 = NodeToStringTransformer.substituteVariable(input2, pc0, pc1);
        assertEquals("Fallback substitution from pc1 failed", expected2, result2);

        // 3. Variable not found in either container – default value should be used
        String input3 = "${missing:-defaultValue}";
        String expected3 = "defaultValue";
        String result3 = NodeToStringTransformer.substituteVariable(input3, pc0, pc1);
        assertEquals("Default value substitution failed", expected3, result3);

        // 4. Variable not found and no default – the variable expression is replaced with
        //    <variableName>_IS_UNDEFINED according to the current implementation
        String input4 = "Undefined ${unknown}";
        String expected4 = "Undefined unknown_IS_UNDEFINED";
        String result4 = NodeToStringTransformer.substituteVariable(input4, pc0, pc1);
        assertEquals("Unresolved variable should be replaced with the undefined marker", expected4, result4);
    }
}
