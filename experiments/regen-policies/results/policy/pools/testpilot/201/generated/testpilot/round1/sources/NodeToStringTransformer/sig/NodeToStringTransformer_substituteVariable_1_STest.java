package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NodeToStringTransformer_substituteVariable_1_STest {

    @Test
    public void testSubstituteVariable() throws Exception {
        // Mock the first property container to return a value for "name"
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc0.getProperty("name")).thenReturn("World");

        // Mock the second property container to return null for any key (no values)
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc1.getProperty(Mockito.anyString())).thenReturn(null);

        // 1. Simple substitution – variable is found in the first container
        String input1 = "Hello ${name}!";
        String result1 = NodeToStringTransformer.substituteVariable(input1, pc0, pc1);
        assertEquals("Hello World!", result1);

        // 2. Variable not found – default value syntax should be used
        String input2 = "${missing:-default}";
        String result2 = NodeToStringTransformer.substituteVariable(input2, pc0, pc1);
        assertEquals("default", result2);
    }
}
