package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /* -------------------------------------------------------------
     * Simple in‑memory implementation of PropertyContainer used by the
     * tests.  It satisfies the contract of the interface without any
     * external dependencies.
     * ------------------------------------------------------------- */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /* -------------------------------------------------------------
     * Helper methods to create literal or variable nodes.
     * ------------------------------------------------------------- */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    private Node variable(Node payload) {
        return new Node(Node.Type.VARIABLE, payload);
    }

    private Node variable(Node payload, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    private Node chain(Node... nodes) {
        for (int i = 0; i < nodes.length - 1; i++) {
            nodes[i].setNext(nodes[i + 1]);
        }
        return nodes[0];
    }

    /* -------------------------------------------------------------
     * 1. Basic literal handling
     * ------------------------------------------------------------- */
    @Test
    public void testTransformLiteralOnly() throws ScanException {
        Node root = literal("hello world");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, new SimplePropertyContainer());
        assertEquals("hello world", transformer.transform());
    }

    /* -------------------------------------------------------------
     * 2. Variable resolution from the first PropertyContainer
     * ------------------------------------------------------------- */
    @Test
    public void testVariableResolvedFromFirstContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "Alice");

        // ${name}
        Node varNode = variable(literal("name"));
        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("Alice", transformer.transform());
    }

    /* -------------------------------------------------------------
     * 3. Variable resolution from the second PropertyContainer
     * ------------------------------------------------------------- */
    @Test
    public void testVariableResolvedFromSecondContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("city", "Paris");

        // ${city}
        Node varNode = variable(literal("city"));
        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    /* -------------------------------------------------------------
     * 4. Variable resolution from a system property when containers are empty
     * ------------------------------------------------------------- */
    @Test
    public void testVariableResolvedFromSystemProperty() throws ScanException {
        String sysKey = "test.sys.prop";
        String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);
        try {
            SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
            // ${test.sys.prop}
            Node varNode = variable(literal(sysKey));
            Node root = varNode;
            NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
            assertEquals(sysValue, transformer.transform());
        } finally {
            System.clearProperty(sysKey);
        }
    }

    /* -------------------------------------------------------------
     * 5. Variable with default part when the key is missing
     * ------------------------------------------------------------- */
    @Test
    public void testVariableWithDefaultWhenMissing() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        // ${missingKey:-defaultValue}
        Node defaultPart = literal("defaultValue");
        Node varNode = variable(literal("missingKey"), defaultPart);
        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("defaultValue", transformer.transform());
    }

    /* -------------------------------------------------------------
     * 6. Undefined property suffix when no default is supplied
     * ------------------------------------------------------------- */
    @Test
    public void testUndefinedPropertySuffix() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        // ${unknown}
        Node varNode = variable(literal("unknown"));
        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        String expected = "unknown" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    /* -------------------------------------------------------------
     * 7. Nested variable resolution (value of a variable contains another variable)
     * ------------------------------------------------------------- */
    @Test
    public void testNestedVariableResolution() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("inner", "World");
        pc0.addSubstitutionProperty("outer", "Hello ${inner}");

        // ${outer}
        Node varNode = variable(literal("outer"));
        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("Hello World", transformer.transform());
    }

    /* -------------------------------------------------------------
     * 8. Circular variable reference detection
     * ------------------------------------------------------------- */
    @Test
    public void testCircularReferenceDetection() {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();

        // Construct a node that refers to itself: ${self}
        // payload is a variable node whose payload is the same variable node again.
        Node recursivePayload = variable(literal("self"));
        Node varNode = variable(recursivePayload);
        // to make the recursion explicit, set the inner variable's payload to the outer node
        ((Node) recursivePayload.payload).payload = varNode; // hack: create a cycle in payload

        Node root = varNode;
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        } catch (ScanException se) {
            fail("Unexpected ScanException: " + se.getMessage());
        }
    }

    /* -------------------------------------------------------------
     * 9. Static substituteVariable convenience method
     * ------------------------------------------------------------- */
    @Test
    public void testStaticSubstituteVariable() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("greeting", "Hi");
        String result = NodeToStringTransformer.substituteVariable("Say ${greeting}!", pc0);
        assertEquals("Say Hi!", result);
    }

    /* -------------------------------------------------------------
     * 10. Private method variableNodeValue – exercised via reflection
     * ------------------------------------------------------------- */
    @Test
    public void testVariableNodeValuePrivateMethod() throws Exception {
        // payload == null -> empty string
        Node varNodeNullPayload = new Node(Node.Type.VARIABLE, null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNodeNullPayload, new SimplePropertyContainer());

        Method m = NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);

        String result = (String) m.invoke(transformer, varNodeNullPayload);
        assertEquals(CoreConstants.EMPTY_STRING, result);

        // payload is a literal node
        Node literalPayload = literal("literalKey");
        Node varNodeLiteral = variable(literalPayload);
        result = (String) m.invoke(transformer, varNodeLiteral);
        assertEquals("literalKey", result);
    }

    /* -------------------------------------------------------------
     * 11. Private method constructRecursionErrorMessage – exercised via reflection
     * ------------------------------------------------------------- */
    @Test
    public void testConstructRecursionErrorMessagePrivateMethod() throws Exception {
        Node varA = variable(literal("A"));
        Node varB = variable(literal("B"));
        Stack<Node> stack = new Stack<>();
        stack.push(varA);
        stack.push(varB);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varA, new SimplePropertyContainer());

        Method m = NodeToStringTransformer.class.getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
        m.setAccessible(true);

        String message = (String) m.invoke(transformer, stack);
        assertTrue(message.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        // The message should contain both variable representations
        assertTrue(message.contains("${A}"));
        assertTrue(message.contains("${B}"));
        assertTrue(message.endsWith("]"));
    }

    /* -------------------------------------------------------------
     * 12. Edge case: empty input string (no nodes)
     * ------------------------------------------------------------- */
    @Test
    public void testEmptyInputString() throws ScanException {
        // Tokenizer will return an empty list, parser will return null (no nodes)
        // substituteVariable should return an empty string.
        String result = NodeToStringTransformer.substituteVariable("", new SimplePropertyContainer());
        assertEquals("", result);
    }
}
