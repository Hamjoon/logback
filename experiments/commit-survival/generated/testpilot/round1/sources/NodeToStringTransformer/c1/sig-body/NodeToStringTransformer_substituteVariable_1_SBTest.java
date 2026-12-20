package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}.
 */
public class NodeToStringTransformer_substituteVariable_1_SBTest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // Mock the two PropertyContainer instances
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 resolves "name" but not "val"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        Mockito.when(pc0.getProperty("val")).thenReturn(null);

        // pc1 resolves "val"
        Mockito.when(pc1.getProperty("val")).thenReturn("42");

        // 1) Variable found in the first container
        String result1 = NodeToStringTransformer.substituteVariable("Hello ${name}!", pc0, pc1);
        assertEquals("Hello World!", result1);

        // 2) Variable not found in the first container, resolved by the second
        String result2 = NodeToStringTransformer.substituteVariable("Value ${val}", pc0, pc1);
        assertEquals("Value 42", result2);
    }
}
