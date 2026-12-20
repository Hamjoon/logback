package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer, PropertyContainer)}.
 * The test covers:
 * <ul>
 *   <li>Successful substitution using the first PropertyContainer.</li>
 *   <li>Behaviour when a variable is not defined in either container.</li>
 *   <li>IllegalArgumentException for malformed variable syntax.</li>
 * </ul>
 */
public class OptionHelper_substVars_6_SBTest {

    @Test
    public void testSubstVars() throws ScanException {
        // --------------------------------------------------------------------
        // Arrange – mock PropertyContainers
        // --------------------------------------------------------------------
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // pc0 provides a value for "host"
        Mockito.when(pc0.getProperty("host")).thenReturn("localhost");
        // pc1 provides a value for "port"
        Mockito.when(pc1.getProperty("port")).thenReturn("8080");
        // Neither container knows "missing"
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);

        // --------------------------------------------------------------------
        // Act & Assert – successful substitution
        // --------------------------------------------------------------------
        String input1 = "http://${host}:${port}/api";
        String expected1 = "http://localhost:8080/api";
        String actual1 = OptionHelper.substVars(input1, pc0, pc1);
        assertEquals("Variable substitution should replace ${host} and ${port}",
                expected1, actual1);

        // --------------------------------------------------------------------
        // Act & Assert – variable not found is replaced with the undefined marker
        // --------------------------------------------------------------------
        // OptionHelper replaces undefined variables with the constant
        // OptionHelper.UNDEFINED_PROPERTY_VALUE which is "missing_IS_UNDEFINED".
        String input2 = "value=${missing}";
        String expected2 = "value=missing_IS_UNDEFINED";
        String actual2 = OptionHelper.substVars(input2, pc0, pc1);
        assertEquals("Undefined variables should be replaced with the undefined marker",
                expected2, actual2);

        // --------------------------------------------------------------------
        // Act & Assert – malformed variable syntax throws IllegalArgumentException
        // --------------------------------------------------------------------
        String malformed = "bad=${host";
        try {
            OptionHelper.substVars(malformed, pc0, pc1);
            fail("Expected IllegalArgumentException for malformed variable syntax");
        } catch (IllegalArgumentException e) {
            // expected – verify message contains the problematic token
            assertTrue(e.getMessage().contains("${host"));
        }
    }
}
