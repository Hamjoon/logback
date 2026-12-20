package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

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

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                // Return an immutable empty map – the test does not need any entries here
                return Collections.emptyMap();
            }
        };
        // Empty second property container
        PropertyContainer pc1 = new PropertyContainer() {
            @Override
            public String getProperty(String key) {
                return null;
            }

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                return Collections.emptyMap();
            }
        };

        String input = "Hello ${name}!";
        String expected = "Hello World!";

        String actual = NodeToStringTransformer.substituteVariable(input, pc0, pc1);
        assertEquals(expected, actual);
    }
}
