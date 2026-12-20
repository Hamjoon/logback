package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class NodeToStringTransformer_substituteVariable_1_SBTest {

    @Test
    public void testSubstituteVariable() throws ScanException {
        // Property container that knows the variable "name"
        PropertyContainer pc0 = new PropertyContainer() {
            @Override
            public String getProperty(String key) {
                return "name".equals(key) ? "World" : null;
            }
        };
        // Empty second property container
        PropertyContainer pc1 = new PropertyContainer() {
            @Override
            public String getProperty(String key) {
                return null;
            }
        };

        String input = "Hello ${name}!";
        String expected = "Hello World!";

        String actual = NodeToStringTransformer.substituteVariable(input, pc0, pc1);
        assertEquals(expected, actual);
    }
}
