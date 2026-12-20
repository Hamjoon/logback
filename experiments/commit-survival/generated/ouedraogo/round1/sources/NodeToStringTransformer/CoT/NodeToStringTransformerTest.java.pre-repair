package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Public methods of {@link NodeToStringTransformer} (extracted):
 *
 * <pre>
 * public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0,
 *                               PropertyContainer propertyContainer1)
 *
 * public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0)
 *
 * public static String substituteVariable(String input,
 *                                         PropertyContainer pc0,
 *                                         PropertyContainer pc1) throws ScanException
 *
 * public String transform() throws ScanException
 * </pre>
 *
 * The tests below cover normal operation, edge‑cases and the recursion detection logic.
 */
public class NodeToStringTransformerTest {

    /**
     * Simple concrete implementation of {@link PropertyContainer} used in the tests.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        void put(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /**
     * Helper to create a literal node.
     */
    private static Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /**
     * Helper to create a variable node.
     *
     * @param key          the variable name (payload is a literal node containing the key)
     * @param defaultPart  optional default part (may be null)
     */
    private static Node variable(String key, Node defaultPart) {
        Node payload = literal(key);
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /**
     * Test that a plain literal node is transformed unchanged.
     */
    @Test
    public void testTransformLiteralOnly() throws Exception {
        Node node = literal("plain text");
        NodeToStringTransformer transformer = new NodeToStringTransformer(node, new SimplePropertyContainer());
        assertEquals("plain text", transformer.transform());
    }

    /**
     * Test variable substitution using the first PropertyContainer.
     */
    @Test
    public void testVariableSubstitutionFromFirstContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("name", "World");

        Node varNode = variable("name", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("World", transformer.transform());
    }

    /**
     * Test variable substitution using the second PropertyContainer when the first does not contain the key.
     */
    @Test
    public void testVariableSubstitutionFromSecondContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.put("city", "Paris");

        Node varNode = variable("city", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    /**
     * Test that an undefined variable without a default part appends the undefined suffix.
     */
    @Test
    public void testUndefinedVariableWithoutDefault() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node varNode = variable("unknownKey", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        String expected = "unknownKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    /**
     * Test that an undefined variable with a default literal returns the default.
     */
    @Test
    public void testUndefinedVariableWithDefaultLiteral() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node defaultPart = literal("defaultValue");
        Node varNode = variable("missing", defaultPart);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("defaultValue", transformer.transform());
    }

    /**
     * Test nested variable substitution: a property value itself contains a variable.
     */
    @Test
    public void testNestedVariableSubstitution() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("outer", "${inner}");
        pc0.put("inner", "final");

        // The payload of the variable node is the literal key "outer".
        Node varNode = variable("outer", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("final", transformer.transform());
    }

    /**
     * Test that a variable whose resolved value is an empty string yields an empty result.
     */
    @Test
    public void testVariableWithEmptyStringValue() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("empty", "");

        Node varNode = variable("empty", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("", transformer.transform());
    }

    /**
     * Test recursion (circular variable reference) detection.
     * The node graph is:
     *   varA -> payload = varB
     *   varB -> payload = varA
     * This should cause an IllegalArgumentException with a message that starts with
     * {@link NodeToStringTransformer#CIRCULAR_VARIABLE_REFERENCE_DETECTED}.
     */
    @Test
    public void testCircularVariableReferenceDetection() {
        // Build varA
        Node varA = new Node(Node.Type.VARIABLE, null);
        // Build varB
        Node varB = new Node(Node.Type.VARIABLE, null);
        // Set payloads to reference each other
        varA.payload = varB; // payload is another variable node
        varB.payload = varA;

        NodeToStringTransformer transformer = new NodeToStringTransformer(varA, new SimplePropertyContainer());

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue("Error message should contain the circular reference prefix",
                    e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        } catch (Exception e) {
            fail("Expected IllegalArgumentException, but got: " + e);
        }
    }

    /**
     * Test the static {@code substituteVariable} helper with a mixed literal/variable input.
     */
    @Test
    public void testStaticSubstituteVariable() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("user", "Alice");
        pc0.put("greeting", "Hello");

        String input = "${greeting}, ${user}!";
        String result = NodeToStringTransformer.substituteVariable(input, pc0, null);
        assertEquals("Hello, Alice!", result);
    }

    /**
     * Test that {@code substituteVariable} throws ScanException for malformed input.
     * The malformed pattern "${unclosed" lacks a closing brace.
     */
    @Test
    public void testStaticSubstituteVariableWithMalformedInput() {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("key", "value");
        String malformed = "${unclosed";

        try {
            NodeToStringTransformer.substituteVariable(malformed, pc0, null);
            fail("Expected ScanException due to malformed variable syntax");
        } catch (ScanException e) {
            // Expected exception – message is not important for the test
        } catch (Exception e) {
            fail("Expected ScanException, but got: " + e);
        }
    }
}
