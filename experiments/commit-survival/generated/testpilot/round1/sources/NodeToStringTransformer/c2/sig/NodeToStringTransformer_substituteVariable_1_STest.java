package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}.
 * The test covers:
 * <ul>
 *   <li>Resolution of a variable from the first PropertyContainer (pc0).</li>
 *   <li>Fallback to the second PropertyContainer (pc1) when pc0 does not contain the key.</li>
 *   <li>Use of a default value when the variable is absent from both containers.</li>
 * </ul>
 */
public class NodeToStringTransformer_substituteVariable_1_STest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // --------------------------------------------------------------------
        // Arrange – create two mock PropertyContainers and define their behaviour
        // --------------------------------------------------------------------
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 knows "name" and returns null for "missing"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);

        // pc1 knows "missing"
        Mockito.when(pc1.getProperty("missing")).thenReturn("FromPC1");

        // --------------------------------------------------------------------
        // Act & Assert – three distinct substitution scenarios in a single test
        // --------------------------------------------------------------------

        // 1. Variable resolved from the first container (pc0)
        String input1 = "Hello ${name}!";
        String result1 = NodeToStringTransformer.substituteVariable(input1, pc0, pc1);
        assertEquals("Hello World!", result1);

        // 2. Variable not present in pc0, resolved from the second container (pc1)
        String input2 = "Value is ${missing}";
        String result2 = NodeToStringTransformer.substituteVariable(input2, pc0, pc1);
        assertEquals("Value is FromPC1", result2);

        // 3. Variable absent from both containers – default value syntax is used
        //    Logback supports the “:-default” syntax (see OptionHelper).
        String input3 = "Default is ${absent:-fallback}";
        String result3 = NodeToStringTransformer.substituteVariable(input3, pc0, pc1);
        assertEquals("Default is fallback", result3);
    }
}
