package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /** Simple mutable PropertyContainer implementation used in the tests */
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
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /** Helper to build a chain of literal nodes */
    private Node createLiteralChain(String... literals) {
        Node head = null;
        Node prev = null;
        for (String s : literals) {
            Node n = new Node(Node.Type.LITERAL, s);
            if (head == null) {
                head = n;
            } else {
                prev.setNext(n);
            }
            prev = n;
        }
        return head;
    }

    /** Helper to create a variable node with a literal key and optional default part */
    private Node createVariableNode(String key, Node defaultPart) {
        Node payload = new Node(Node.Type.LITERAL, key);
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /** Test that a chain of literal nodes is concatenated correctly */
    @Test
    public void testTransformLiteralsOnly() throws ScanException {
        Node literals = createLiteralChain("Hello", " ", "World", "!");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literals,
                new SimplePropertyContainer(), null);
        assertEquals("Hello World!", transformer.transform());
    }

    /** Test variable substitution using the first PropertyContainer */
    @Test
    public void testVariableLookupFirstContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("name", "Alice");
        Node varNode = createVariableNode("name", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, null);
        assertEquals("Alice", transformer.transform());
    }

    /** Test variable substitution falling back to the second PropertyContainer */
    @Test
    public void testVariableLookupSecondContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.put("city", "Paris");
        Node varNode = createVariableNode("city", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    /** Test variable substitution using a system property when containers miss the key */
    @Test
    public void testVariableLookupSystemProperty() throws ScanException {
        String key = "my.test.prop";
        String value = "systemValue";
        System.setProperty(key, value);
        try {
            SimplePropertyContainer pc0 = new SimplePropertyContainer();
            Node varNode = createVariableNode(key, null);
            NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, null);
            assertEquals(value, transformer.transform());
        } finally {
            System.clearProperty(key);
        }
    }

    /** Test that a missing variable without a default part appends the undefined suffix */
    @Test
    public void testMissingVariableWithoutDefault() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        Node varNode = createVariableNode("unknownKey", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, null);
        String expected = "unknownKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    /** Test that a missing variable with a default literal part uses the default */
    @Test
    public void testMissingVariableWithDefaultLiteral() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        Node defaultLiteral = new Node(Node.Type.LITERAL, "defaultValue");
        Node varNode = createVariableNode("missing", defaultLiteral);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, null);
        assertEquals("defaultValue", transformer.transform());
    }

    /** Test that a missing variable with a default that itself contains another variable works */
    @Test
    public void testMissingVariableWithDefaultVariable() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.put("inner", "innerValue");
        Node innerVar = createVariableNode("inner", null);
        Node varNode = createVariableNode("outer", innerVar);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, null);
        assertEquals("innerValue", transformer.transform());
    }

    /** Test recursion detection when a variable references itself via default part */
    @Test
    public void testRecursionDetection() {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        // variable node whose default part is itself -> direct recursion
        Node varNode = createVariableNode("loop", null);
        // deliberately set defaultPart to the same node to create a cycle
        // (the constructor with defaultPart is not used; we set it via reflection-like access)
        // Since the field is package-private (Object defaultPart) we can set it via the constructor that accepts it.
        Node recursiveVar = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "loop"), varNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(recursiveVar, pc0, null);
        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue(msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // The error message should contain the variable representation ${loop}
            assertTrue(msg.contains("${loop}"));
        } catch (ScanException e) {
            fail("Unexpected ScanException: " + e.getMessage());
        }
    }

    /** Test variableNodeValue for literal payload */
    @Test
    public void testVariableNodeValueLiteral() throws Exception {
        Node varNode = createVariableNode("abc", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(), null);
        // Use reflection to invoke the private method variableNodeValue
        java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        String result = (String) m.invoke(transformer, varNode);
        assertEquals("abc", result);
    }

    /** Test variableNodeValue for nested variable payload */
    @Test
    public void testVariableNodeValueNestedVariable() throws Exception {
        // inner variable payload
        Node innerVar = createVariableNode("innerKey", null);
        // outer variable whose payload is the inner variable node
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);
        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar,
                new SimplePropertyContainer(), null);
        java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        String result = (String) m.invoke(transformer, outerVar);
        // Expected format: " ? innerKey"
        assertEquals(" ? innerKey", result);
    }

    /** Test constructRecursionErrorMessage builds the expected string */
    @Test
    public void testConstructRecursionErrorMessage() throws Exception {
        Node varA = createVariableNode("A", null);
        Node varB = createVariableNode("B", null);
        Stack<Node> stack = new Stack<>();
        stack.push(varA);
        stack.push(varB);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varA,
                new SimplePropertyContainer(), null);
        java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod(
                "constructRecursionErrorMessage", Stack.class);
        m.setAccessible(true);
        String msg = (String) m.invoke(transformer, stack);
        String expectedPrefix = NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED;
        assertTrue(msg.startsWith(expectedPrefix));
        assertTrue(msg.contains("${A}"));
        assertTrue(msg.contains("${B}"));
        assertTrue(msg.contains(" --> "));
        assertTrue(msg.endsWith("]"));
    }

    /** Test haveVisitedNodeAlready correctly identifies previously visited nodes */
    @Test
    public void testHaveVisitedNodeAlready() throws Exception {
        Node lit1 = new Node(Node.Type.LITERAL, "x");
        Node lit2 = new Node(Node.Type.LITERAL, "x"); // same payload but different instance
        Stack<Node> stack = new Stack<>();
        stack.push(lit1);
        NodeToStringTransformer transformer = new NodeToStringTransformer(lit1,
                new SimplePropertyContainer(), null);
        java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod(
                "haveVisitedNodeAlready", Node.class, Stack.class);
        m.setAccessible(true);
        // Should be true because equalNodes compares type and payload
        assertTrue((Boolean) m.invoke(transformer, lit2, stack));
        // Different payload
        Node lit3 = new Node(Node.Type.LITERAL, "y");
        assertFalse((Boolean) m.invoke(transformer, lit3, stack));
    }

    /** Test equalNodes respects type, payload and defaultPart */
    @Test
    public void testEqualNodes() throws Exception {
        Node payload = new Node(Node.Type.LITERAL, "key");
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node node1 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        Node node2 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        NodeToStringTransformer transformer = new NodeToStringTransformer(node1,
                new SimplePropertyContainer(), null);
        java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod(
                "equalNodes", Node.class, Node.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(transformer, node1, node2));

        // Change defaultPart
        Node node3 = new Node(Node.Type.VARIABLE, payload, new Node(Node.Type.LITERAL, "other"));
        assertFalse((Boolean) m.invoke(transformer, node1, node3));
    }

    /** Test that lookupKey respects the order: pc0, pc1, system property, env */
    @Test
    public void testLookupKeyOrder() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc0.put("k1", "v0");
        pc1.put("k2", "v1");
        String sysKey = "k3";
        String sysVal = "v2";
        System.setProperty(sysKey, sysVal);
        try {
            NodeToStringTransformer transformer = new NodeToStringTransformer(
                    new Node(Node.Type.LITERAL, ""), pc0, pc1);
            java.lang.reflect.Method m = NodeToStringTransformer.class.getDeclaredMethod(
                    "lookupKey", String.class);
            m.setAccessible(true);

            assertEquals("v0", m.invoke(transformer, "k1"));
            assertEquals("v1", m.invoke(transformer, "k2"));
            assertEquals("v2", m.invoke(transformer, "k3"));
            // env lookup cannot be reliably tested; just ensure null for unknown key
            assertNull(m.invoke(transformer, "nonexistent"));
        } finally {
            System.clearProperty(sysKey);
        }
    }
}
