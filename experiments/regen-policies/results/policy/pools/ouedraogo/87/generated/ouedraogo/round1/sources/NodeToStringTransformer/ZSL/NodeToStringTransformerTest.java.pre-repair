package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    private static final String TEST_SYSTEM_KEY = "nodeToStringTransformer.test.key";

    private String originalSystemProperty;

    /**
     * Minimal concrete {@link PropertyContainer} implementation used only for testing.
     */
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

    @Before
    public void setUp() {
        // Preserve any existing system property so we can restore it later
        originalSystemProperty = System.getProperty(TEST_SYSTEM_KEY);
    }

    @After
    public void tearDown() {
        // Restore original system property to avoid side‑effects on other tests
        if (originalSystemProperty != null) {
            System.setProperty(TEST_SYSTEM_KEY, originalSystemProperty);
        } else {
            System.clearProperty(TEST_SYSTEM_KEY);
        }
    }

    /**
     * Helper to invoke private methods via reflection.
     */
    private Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**
     * Test that a simple literal node is transformed correctly.
     */
    @Test
    public void testLiteralOnly() throws Exception {
        Node literal = new Node(Node.Type.LITERAL, "Hello World");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literal,
                new SimplePropertyContainer());
        String result = transformer.transform();
        assertEquals("Hello World", result);
    }

    /**
     * Test variable substitution when the key is present in the first property container.
     */
    @Test
    public void testVariableResolvedFromFirstContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("myKey", "myValue");

        // payload that builds the key "myKey"
        Node keyNode = new Node(Node.Type.LITERAL, "myKey");
        Node variable = new Node(Node.Type.VARIABLE, keyNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(variable, pc0);
        String result = transformer.transform();
        assertEquals("myValue", result);
    }

    /**
     * Test variable substitution when the key is missing and a default part is supplied.
     */
    @Test
    public void testVariableWithDefaultWhenKeyMissing() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        // key = "unknown"
        Node keyNode = new Node(Node.Type.LITERAL, "unknown");
        // default literal = "defaultValue"
        Node defaultNode = new Node(Node.Type.LITERAL, "defaultValue");
        Node variable = new Node(Node.Type.VARIABLE, keyNode, defaultNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(variable, pc0);
        String result = transformer.transform();
        assertEquals("defaultValue", result);
    }

    /**
     * Test that a variable can resolve to another variable (nested substitution).
     */
    @Test
    public void testNestedVariableResolution() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("inner", "innerValue");
        pc0.addSubstitutionProperty("outer", "${inner}");

        // outer variable
        Node outerKey = new Node(Node.Type.LITERAL, "outer");
        Node outerVar = new Node(Node.Type.VARIABLE, outerKey);

        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar, pc0);
        String result = transformer.transform();
        // The outer resolves to "${inner}" which is then parsed and resolved to "innerValue"
        assertEquals("innerValue", result);
    }

    /**
     * Test that system properties are consulted when the key is not present in any PropertyContainer.
     */
    @Test
    public void testLookupSystemProperty() throws Exception {
        System.setProperty(TEST_SYSTEM_KEY, "systemValue");

        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer(); // empty

        Node keyNode = new Node(Node.Type.LITERAL, TEST_SYSTEM_KEY);
        Node variable = new Node(Node.Type.VARIABLE, keyNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(variable, pc0, pc1);
        String result = transformer.transform();
        assertEquals("systemValue", result);
    }

    /**
     * Test that the transformer throws an {@link IllegalArgumentException} with a proper
     * recursion detection message when a circular variable reference is encountered.
     */
    @Test
    public void testCircularVariableReferenceDetection() throws Exception {
        // Create a variable node that references itself via its payload.
        Node selfReferencingVar = new Node(Node.Type.VARIABLE, null);
        // Payload is the variable node itself → recursion.
        // Use reflection to set the private payload field because the constructor expects an Object.
        // Since the constructor already allowed us to pass the node itself, we simply recreate it:
        selfReferencingVar = new Node(Node.Type.VARIABLE, selfReferencingVar);

        NodeToStringTransformer transformer = new NodeToStringTransformer(selfReferencingVar,
                new SimplePropertyContainer());

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue("Message should contain the circular reference marker",
                    msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            assertTrue("Message should contain the variable representation",
                    msg.contains("${ ?  }")); // variableNodeValue for self‑reference yields " ? "
        }
    }

    /**
     * Directly test the private {@code variableNodeValue} method via reflection.
     */
    @Test
    public void testVariableNodeValue() throws Exception {
        NodeToStringTransformer transformer = new NodeToStringTransformer(null, new SimplePropertyContainer());

        // Case 1: payload null → empty string
        Node varNullPayload = new Node(Node.Type.VARIABLE, null);
        String result1 = (String) invokePrivate(transformer, "variableNodeValue",
                new Class[]{Node.class}, varNullPayload);
        assertEquals(CoreConstants.EMPTY_STRING, result1);

        // Case 2: payload literal
        Node literalPayload = new Node(Node.Type.LITERAL, "literalKey");
        Node varLiteral = new Node(Node.Type.VARIABLE, literalPayload);
        String result2 = (String) invokePrivate(transformer, "variableNodeValue",
                new Class[]{Node.class}, varLiteral);
        assertEquals("literalKey", result2);

        // Case 3: payload variable (nested)
        Node innerVar = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "inner"));
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);
        String result3 = (String) invokePrivate(transformer, "variableNodeValue",
                new Class[]{Node.class}, outerVar);
        assertEquals(" ? inner", result3);
    }

    /**
     * Verify that {@code haveVisitedNodeAlready} correctly detects previously visited nodes.
     */
    @Test
    public void testHaveVisitedNodeAlready() throws Exception {
        NodeToStringTransformer transformer = new NodeToStringTransformer(null, new SimplePropertyContainer());

        Node nodeA = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "a"));
        Node nodeB = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "b"));
        Stack<Node> stack = new Stack<>();
        stack.push(nodeA);

        boolean visitedA = (boolean) invokePrivate(transformer, "haveVisitedNodeAlready",
                new Class[]{Node.class, Stack.class}, nodeA, stack);
        boolean visitedB = (boolean) invokePrivate(transformer, "haveVisitedNodeAlready",
                new Class[]{Node.class, Stack.class}, nodeB, stack);

        assertTrue("Node A should be reported as already visited", visitedA);
        assertFalse("Node B should not be reported as visited", visitedB);
    }

    /**
     * Test that {@code equalNodes} correctly distinguishes nodes based on type, payload and defaultPart.
     */
    @Test
    public void testEqualNodes() throws Exception {
        NodeToStringTransformer transformer = new NodeToStringTransformer(null, new SimplePropertyContainer());

        Node payload1 = new Node(Node.Type.LITERAL, "key");
        Node payload2 = new Node(Node.Type.LITERAL, "key");
        Node default1 = new Node(Node.Type.LITERAL, "def");
        Node default2 = new Node(Node.Type.LITERAL, "def");

        Node node1 = new Node(Node.Type.VARIABLE, payload1, default1);
        Node node2 = new Node(Node.Type.VARIABLE, payload2, default2);
        Node node3 = new Node(Node.Type.VARIABLE, payload2); // no defaultPart

        boolean eq12 = (boolean) invokePrivate(transformer, "equalNodes",
                new Class[]{Node.class, Node.class}, node1, node2);
        boolean eq13 = (boolean) invokePrivate(transformer, "equalNodes",
                new Class[]{Node.class, Node.class}, node1, node3);

        assertTrue("Nodes with same type, payload and defaultPart should be equal", eq12);
        assertFalse("Nodes differing in defaultPart should not be equal", eq13);
    }

    /**
     * Ensure that when a variable is not resolvable and has no default,
     * the undefined property suffix is appended.
     */
    @Test
    public void testUndefinedPropertySuffix() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node keyNode = new Node(Node.Type.LITERAL, "nonexistent");
        Node variable = new Node(Node.Type.VARIABLE, keyNode); // no default

        NodeToStringTransformer transformer = new NodeToStringTransformer(variable, pc0);
        String result = transformer.transform();
        assertEquals("nonexistent" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX, result);
    }

    /**
     * Test the static {@code substituteVariable} convenience method.
     */
    @Test
    public void testStaticSubstituteVariable() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "Alice");

        String input = "Hello ${name}!";
        String result = NodeToStringTransformer.substituteVariable(input, pc0, null);
        assertEquals("Hello Alice!", result);
    }

    /**
     * Test that an empty default literal is respected (i.e., returns empty string).
     */
    @Test
    public void testEmptyDefaultLiteral() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node keyNode = new Node(Node.Type.LITERAL, "missing");
        Node emptyDefault = new Node(Node.Type.LITERAL, ""); // empty string default
        Node variable = new Node(Node.Type.VARIABLE, keyNode, emptyDefault);

        NodeToStringTransformer transformer = new NodeToStringTransformer(variable, pc0);
        String result = transformer.transform();
        assertEquals("", result);
    }
}
