package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}.
 */
public class NodeToStringTransformer_substituteVariable_1_STest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // Mock the two PropertyContainer instances used by the transformer.
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // --------------------------------------------------------------------
        // 1. Simple substitution – the variable is resolved from the second container.
        // --------------------------------------------------------------------
        Mockito.when(pc0.getProperty("name")).thenReturn(null);
        Mockito.when(pc1.getProperty("name")).thenReturn("World");

        String simple = NodeToStringTransformer.substituteVariable("Hello ${name}!", pc0, pc1);
        assertEquals("Hello World!", simple);

        // --------------------------------------------------------------------
        // 2. Missing variable with a default value – the default should be used.
        // --------------------------------------------------------------------
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);

        String withDefault = NodeToStringTransformer.substituteVariable("${missing:-DefaultValue}", pc0, pc1);
        assertEquals("DefaultValue", withDefault);

        // --------------------------------------------------------------------
        // 3. Multiple variables and an escaped variable reference.
        //    The escaped reference (preceded by a back‑slash) is treated by the
        //    current implementation as an undefined variable, resulting in the
        //    placeholder "<name>_IS_UNDEFINED" prefixed by the original back‑slash.
        // --------------------------------------------------------------------
        Mockito.when(pc0.getProperty("first")).thenReturn("One");
        Mockito.when(pc1.getProperty("second")).thenReturn("Two");

        String complex = NodeToStringTransformer.substituteVariable(
                "Vals: ${first}, ${second}, \\${notAVar}", pc0, pc1);
        // According to the current behaviour, the escaped sequence becomes
        // "\notAVar_IS_UNDEFINED".
        assertEquals("Vals: One, Two, \\notAVar_IS_UNDEFINED", complex);
    }
}
