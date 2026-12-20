package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NodeToStringTransformer}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>public API – {@code substituteVariable} and {@code transform}</li>
 *   <li>private helpers – {@code lookupKey}, {@code handleLiteral},
 *       {@code variableNodeValue}, {@code constructRecursionErrorMessage},
 *       {@code haveVisitedNodeAlready} and {@code equalNodes}</li>
 *   <li>typical use cases, edge cases and error scenarios</li>
 * </ul>
 *
 * <p>All tests use only the public constructors / methods that appear in the
 * provided source code.  No mocking of Logback interfaces is performed; a
 * lightweight in‑memory {@link SimplePropertyContainer} is used instead.
 */
public class NodeToStringTransformerTest {

    /** Simple in‑memory implementation of {@link PropertyContainer}. */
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

    private SimplePropertyContainer pc0;
    private SimplePropertyContainer pc1;

    @Before
    public void setUp() {
        pc0 = new SimplePropertyContainer();
        pc1 = new SimplePropertyContainer();
    }

    @After
    public void tearDown() {
        // clear any system properties we may have set
        System.clearProperty("sysKey");
    }

    /** Helper to create a literal node. */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /** Helper to create a variable node with optional default part. */
    private Node variable(String key, Node defaultPart) {
        Node keyNode = literal(key);
        if (defaultPart == null) {
            return new Node(Node.Type.VARIABLE, keyNode);
        } else {
            return new Node(Node.Type.VARIABLE, keyNode, defaultPart);
        }
    }

    /** Helper to chain nodes (setNext) and return the head of the chain. */
    private Node chain(Node... nodes) {
        for (int i = 0; i < nodes.length - 1; i++) {
            nodes[i].setNext(nodes[i + 1]);
        }
        return nodes[0];
    }

    /* --------------------------------------------------------------------- */
    /*  PUBLIC API TESTS                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTransformLiteralOnly() throws Exception {
        Node root = literal("hello world");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("hello world", transformer.transform());
    }

    @Test
    public void testTransformSimpleVariableFromFirstContainer() throws Exception {
        pc0.addSubstitutionProperty("name", "Alice");
        Node root = variable("name", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("Alice", transformer.transform());
    }

    @Test
    public void testTransformVariableFallsBackToSecondContainer() throws Exception {
        pc1.addSubstitutionProperty("city", "Paris");
        Node root = variable("city", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    @Test
    public void testTransformVariableFromSystemProperty() throws Exception {
        System.setProperty("sysKey", "sysValue");
        Node root = variable("sysKey", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("sysValue", transformer.transform());
    }

    @Test
    public void testTransformUndefinedVariableWithDefault() throws Exception {
        Node defaultNode = literal("defaultVal");
        Node root = variable("missing", defaultNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("defaultVal", transformer.transform());
    }

    @Test
    public void testTransformUndefinedVariableWithoutDefault() throws Exception {
        Node root = variable("unknownKey", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        String expected = "unknownKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    @Test
    public void testSubstituteVariableStaticMethod() throws Exception {
        pc0.addSubstitutionProperty("greeting", "Hello");
        String result = NodeToStringTransformer.substituteVariable("${greeting} World", pc0, null);
        assertEquals("Hello World", result);
    }

    @Test
    public void testCircularReferenceDetection() throws Exception {
        // a -> ${b}, b -> ${a}
        pc0.addSubstitutionProperty("a", "${b}");
        pc0.addSubstitutionProperty("b", "${a}");
        Node root = variable("a", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // the message should contain both variable expansions
            assertTrue(e.getMessage().contains("${a}"));
            assertTrue(e.getMessage().contains("${b}"));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  PRIVATE METHOD TESTS (via reflection)                               */
    /* --------------------------------------------------------------------- */

    private Method getPrivateMethod(String name, Class<?>... paramTypes) throws Exception {
        Method m = NodeToStringTransformer.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m;
    }

    @Test
    public void testLookupKeyOrder() throws Exception {
        pc0.addSubstitutionProperty("k0", "v0");
        pc1.addSubstitutionProperty("k1", "v1");
        // set a system property for k2
        System.setProperty("k2", "v2");

        Node dummy = literal(""); // payload not used for lookupKey
        NodeToStringTransformer transformer = new NodeToStringTransformer(dummy, pc0, pc1);

        Method lookupKey = getPrivateMethod("lookupKey", String.class);
        assertEquals("v0", lookupKey.invoke(transformer, "k0"));
        assertEquals("v1", lookupKey.invoke(transformer, "k1"));
        assertEquals("v2", lookupKey.invoke(transformer, "k2"));
        // non‑existent key yields null
        assertNull(lookupKey.invoke(transformer, "unknown"));
    }

    @Test
    public void testHandleLiteralViaReflection() throws Exception {
        Node dummy = literal("");
        NodeToStringTransformer transformer = new NodeToStringTransformer(dummy, pc0);
        Method handleLiteral = getPrivateMethod("handleLiteral", Node.class, StringBuilder.class);
        StringBuilder sb = new StringBuilder();
        handleLiteral.invoke(transformer, literal("text"), sb);
        assertEquals("text", sb.toString());
    }

    @Test
    public void testVariableNodeValueLiteralPayload() throws Exception {
        Node varNode = variable("key", null);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        Method variableNodeValue = getPrivateMethod("variableNodeValue", Node.class);
        String result = (String) variableNodeValue.invoke(transformer, varNode);
        assertEquals("key", result);
    }

    @Test
    public void testVariableNodeValueNestedVariablePayload() throws Exception {
        // inner variable ${inner}
        Node innerVar = variable("inner", null);
        // outer variable ${${inner}}
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);
        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar, pc0);
        Method variableNodeValue = getPrivateMethod("variableNodeValue", Node.class);
        String result = (String) variableNodeValue.invoke(transformer, outerVar);
        // expected format: " ? " + inner value
        assertEquals(" ? inner", result);
    }

    @Test
    public void testConstructRecursionErrorMessage() throws Exception {
        // Build two variable nodes: ${a} and ${b}
        Node aVar = variable("a", null);
        Node bVar = variable("b", null);
        Stack<Node> stack = new Stack<>();
        stack.push(aVar);
        stack.push(bVar);
        Node dummy = literal("");
        NodeToStringTransformer transformer = new NodeToStringTransformer(dummy, pc0);
        Method constructMsg = getPrivateMethod("constructRecursionErrorMessage", Stack.class);
        String msg = (String) constructMsg.invoke(transformer, stack);
        String expectedPrefix = NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED;
        assertTrue(msg.startsWith(expectedPrefix));
        assertTrue(msg.contains("${a}"));
        assertTrue(msg.contains("${b}"));
        assertTrue(msg.endsWith("]"));
    }

    @Test
    public void testEqualNodesAndHaveVisitedNodeAlready() throws Exception {
        Node node1 = variable("key", null);
        Node node2 = variable("key", null);
        Node node3 = variable("other", null);

        NodeToStringTransformer transformer = new NodeToStringTransformer(node1, pc0);
        Method equalNodes = getPrivateMethod("equalNodes", Node.class, Node.class);
        Method haveVisited = getPrivateMethod("haveVisitedNodeAlready", Node.class, Stack.class);

        // equalNodes should report true for node1 vs node2
        assertTrue((Boolean) equalNodes.invoke(transformer, node1, node2));
        // and false for node1 vs node3
        assertFalse((Boolean) equalNodes.invoke(transformer, node1, node3));

        // haveVisitedNodeAlready: empty stack -> false
        Stack<Node> emptyStack = new Stack<>();
        assertFalse((Boolean) haveVisited.invoke(transformer, node1, emptyStack));

        // after pushing node2 (which is equal to node1) -> true
        Stack<Node> stack = new Stack<>();
        stack.push(node2);
        assertTrue((Boolean) haveVisited.invoke(transformer, node1, stack));

        // node3 not equal -> false
        assertFalse((Boolean) haveVisited.invoke(transformer, node3, stack));
    }

    /* --------------------------------------------------------------------- */
    /*  COMBINED CHAIN TESTS                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMixedChainLiteralVariableLiteral() throws Exception {
        // "Start-" ${name} "-End"
        pc0.addSubstitutionProperty("name", "Bob");
        Node start = literal("Start-");
        Node var = variable("name", null);
        Node end = literal("-End");
        Node root = chain(start, var, end);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("Start-Bob-End", transformer.transform());
    }

    @Test
    public void testVariableWithDefaultThatContainsAnotherVariable() throws Exception {
        // ${missing:-${fallback}}
        pc0.addSubstitutionProperty("fallback", "OK");
        Node fallbackVar = variable("fallback", null);
        Node defaultNode = chain(fallbackVar);
        Node root = variable("missing", defaultNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("OK", transformer.transform());
    }
}
