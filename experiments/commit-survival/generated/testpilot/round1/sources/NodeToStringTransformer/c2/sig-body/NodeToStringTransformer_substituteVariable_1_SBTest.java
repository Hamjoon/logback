package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}.
 */
public class NodeToStringTransformer_substituteVariable_1_SBTest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // Mock the primary PropertyContainer (pc0)
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        // Known property "name" should resolve to "World"
        Mockito.when(pc0.getProperty("name")).thenReturn("World");
        // Unknown property "missing" resolves to null (default behaviour)
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);

        // 1. Simple substitution – property is present
        String input1 = "Hello ${name}";
        String result1 = NodeToStringTransformer.substituteVariable(input1, pc0, null);
        assertEquals("Hello World", result1);

        // 2. Substitution with default value – property is absent, default should be used
        String input2 = "${missing:-DefaultValue}";
        String result2 = NodeToStringTransformer.substituteVariable(input2, pc0, null);
        assertEquals("DefaultValue", result2);
    }
}
