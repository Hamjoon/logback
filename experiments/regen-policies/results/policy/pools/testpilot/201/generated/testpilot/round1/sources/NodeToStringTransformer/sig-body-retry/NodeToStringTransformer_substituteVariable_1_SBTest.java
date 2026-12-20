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
        // Arrange: create two mock PropertyContainers
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 supplies the value for "first"
        Mockito.when(pc0.getProperty("first")).thenReturn("ONE");
        // pc1 supplies the value for "second"
        Mockito.when(pc1.getProperty("second")).thenReturn("TWO");
        // No stubbing for other property names – they will return null by default

        // Input string contains three variable placeholders
        String input = "a${first}b${second}c${missing}d";

        // Act: invoke the method under test
        String result = NodeToStringTransformer.substituteVariable(input, pc0, pc1);

        // Assert: defined variables are substituted, undefined variables become
        //   <variableName>_IS_UNDEFINED (as per Logback's implementation)
        String expected = "aONEbTWOcmissing_IS_UNDEFINEDd";
        assertEquals(expected, result);
    }
}
