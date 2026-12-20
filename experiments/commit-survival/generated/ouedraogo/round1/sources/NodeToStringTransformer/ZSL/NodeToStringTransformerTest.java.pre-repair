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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /** Simple {@link PropertyContainer} implementation used in the tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            this.map = map;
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

    private static final String SYS_PROP_KEY = "nodeToStringTransformerTest.sysKey";
    private static final String SYS_PROP_VAL = "systemValue";

    @Before
    public void setUpSystemProperty() {
        System.setProperty(SYS_PROP_KEY, SYS_PROP_VAL);
    }

    @After
    public void clearSystemProperty() {
        System.clearProperty(SYS_PROP_KEY);
    }

    /** Helper to invoke private methods via reflection. */
    private Object invokePrivate(Method method, Object target, Object... args) throws Exception {
        method.setAccessible(true);
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException ite) {
            // unwrap
            throw (Exception) ite.getTargetException();
        }
    }

    @Test
    public void testLiteralOnly() throws Exception {
        Node literal = new Node(Node.Type.LITERAL, "Hello World");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literal,
                new SimplePropertyContainer(Collections.emptyMap()));
        assertEquals("Hello World", transformer.transform());
    }

    @Test
    public void testSimpleVariableSubstitution() throws Exception {
        // property container with key "name" -> "Bob"
        Map<String, String> map = new HashMap<>();
        map.put("name", "Bob");
        PropertyContainer pc = new SimplePropertyContainer(map);

        // variable node: ${name}
        Node keyNode = new Node(Node.Type.LITERAL, "name");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("Bob", transformer.transform());
    }

    @Test
    public void testVariableWithDefaultWhenMissing() throws Exception {
        // empty property container
        PropertyContainer pc = new SimplePropertyContainer(Collections.emptyMap());

        // ${missing:-defaultValue}
        Node keyNode = new Node(Node.Type.LITERAL, "missing");
        Node defaultNode = new Node(Node.Type.LITERAL, "defaultValue");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode, defaultNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("defaultValue", transformer.transform());
    }

    @Test
    public void testLookupOrderBetweenContainers() throws Exception {
        // pc0 has the key, pc1 also has the same key with a different value
        Map<String, String> map0 = new HashMap<>();
        map0.put("key", "valueFrom0");
        Map<String, String> map1 = new HashMap<>();
        map1.put("key", "valueFrom1");

        PropertyContainer pc0 = new SimplePropertyContainer(map0);
        PropertyContainer pc1 = new SimplePropertyContainer(map1);

        Node keyNode = new Node(Node.Type.LITERAL, "key");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);

        // Expect value from pc0 (higher priority)
        NodeToStringTransformer t1 = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("valueFrom0", t1.transform());

        // When pc0 does not contain the key, fallback to pc1
        PropertyContainer emptyPc0 = new SimplePropertyContainer(Collections.emptyMap());
        NodeToStringTransformer t2 = new NodeToStringTransformer(varNode, emptyPc0, pc1);
        assertEquals("valueFrom1", t2.transform());
    }

    @Test
    public void testSystemPropertyFallback() throws Exception {
        // No property containers, rely on system property
        Node keyNode = new Node(Node.Type.LITERAL, SYS_PROP_KEY);
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(Collections.emptyMap()));
        assertEquals(SYS_PROP_VAL, transformer.transform());
    }

    @Test
    public void testVariableNodeValueWithLiteralPayload() throws Exception {
        Node payload = new Node(Node.Type.LITERAL, "myKey");
        Node varNode = new Node(Node.Type.VARIABLE, payload);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(Collections.emptyMap()));

        Method method = NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        String result = (String) invokePrivate(method, transformer, varNode);
        assertEquals("myKey", result);
    }

    @Test
    public void testVariableNodeValueWithVariablePayload() throws Exception {
        // inner variable payload
        Node innerPayload = new Node(Node.Type.LITERAL, "inner");
        Node innerVar = new Node(Node.Type.VARIABLE, innerPayload);
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);

        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar,
                new SimplePropertyContainer(Collections.emptyMap()));

        Method method = NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        String result = (String) invokePrivate(method, transformer, outerVar);
        // Expected format: " ? inner"
        assertEquals(" ? inner", result);
    }

    @Test
    public void testConstructRecursionErrorMessageFormatting() throws Exception {
        // Build a small stack: var1 -> var2
        Node payload1 = new Node(Node.Type.LITERAL, "a");
        Node var1 = new Node(Node.Type.VARIABLE, payload1);
        Node payload2 = new Node(Node.Type.LITERAL, "b");
        Node var2 = new Node(Node.Type.VARIABLE, payload2);

        Stack<Node> stack = new Stack<>();
        stack.push(var1);
        stack.push(var2);

        NodeToStringTransformer transformer = new NodeToStringTransformer(var1,
                new SimplePropertyContainer(Collections.emptyMap()));
        Method method = NodeToStringTransformer.class.getDeclaredMethod("constructRecursionErrorMessage",
                Stack.class);
        String msg = (String) invokePrivate(method, transformer, stack);

        assertTrue(msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        // Should contain both variable representations
        assertThat(msg, Matchers.containsString("${a}"));
        assertThat(msg, Matchers.containsString("${b}"));
        assertThat(msg, Matchers.containsString(" --> "));
        assertTrue(msg.endsWith("]"));
    }

    @Test
    public void testHaveVisitedNodeAlreadyDetectsRecursion() throws Exception {
        // Create a variable node
        Node keyNode = new Node(Node.Type.LITERAL, "key");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);

        // Prepare a stack that already contains varNode
        Stack<Node> stack = new Stack<>();
        stack.push(varNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(Collections.emptyMap()));

        // Access private handleVariable to trigger the recursion check
        Method handleVariable = NodeToStringTransformer.class.getDeclaredMethod(
                "handleVariable", Node.class, StringBuilder.class, Stack.class);

        StringBuilder sb = new StringBuilder();
        try {
            invokePrivate(handleVariable, transformer, varNode, sb, stack);
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        }
    }

    @Test
    public void testEqualNodesLogic() throws Exception {
        // Two identical literal nodes
        Node n1 = new Node(Node.Type.LITERAL, "same");
        Node n2 = new Node(Node.Type.LITERAL, "same");
        NodeToStringTransformer transformer = new NodeToStringTransformer(n1,
                new SimplePropertyContainer(Collections.emptyMap()));

        Method eqMethod = NodeToStringTransformer.class.getDeclaredMethod("equalNodes", Node.class, Node.class);
        boolean eq = (boolean) invokePrivate(eqMethod, transformer, n1, n2);
        assertTrue(eq);

        // Different payload
        Node n3 = new Node(Node.Type.LITERAL, "different");
        boolean neq = (boolean) invokePrivate(eqMethod, transformer, n1, n3);
        assertFalse(neq);
    }

    @Test
    public void testLookupKeyOrderViaReflection() throws Exception {
        Map<String, String> map0 = new HashMap<>();
        map0.put("k", "v0");
        Map<String, String> map1 = new HashMap<>();
        map1.put("k", "v1");
        PropertyContainer pc0 = new SimplePropertyContainer(map0);
        PropertyContainer pc1 = new SimplePropertyContainer(map1);

        Node dummy = new Node(Node.Type.LITERAL, "dummy");
        NodeToStringTransformer transformer = new NodeToStringTransformer(dummy, pc0, pc1);

        Method lookupMethod = NodeToStringTransformer.class.getDeclaredMethod("lookupKey", String.class);
        String result = (String) invokePrivate(lookupMethod, transformer, "k");
        assertEquals("v0", result); // pc0 has priority

        // When pc0 lacks the key, pc1 should be used
        PropertyContainer emptyPc0 = new SimplePropertyContainer(Collections.emptyMap());
        NodeToStringTransformer transformer2 = new NodeToStringTransformer(dummy, emptyPc0, pc1);
        String result2 = (String) invokePrivate(lookupMethod, transformer2, "k");
        assertEquals("v1", result2);
    }

    @Test
    public void testStaticSubstituteVariableConvenienceMethod() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("user", "Alice");
        PropertyContainer pc = new SimplePropertyContainer(map);
        String input = "Hello ${user}!";
        String result = NodeToStringTransformer.substituteVariable(input, pc);
        assertEquals("Hello Alice!", result);
    }

    @Test
    public void testVariableWithNestedVariableExpansion() throws Exception {
        // pc contains key "inner" -> "World"
        // pc also contains key "greeting" -> "Hello ${inner}"
        Map<String, String> map = new HashMap<>();
        map.put("inner", "World");
        map.put("greeting", "Hello ${inner}");
        PropertyContainer pc = new SimplePropertyContainer(map);

        // ${greeting}
        Node keyNode = new Node(Node.Type.LITERAL, "greeting");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("Hello World", transformer.transform());
    }
}
