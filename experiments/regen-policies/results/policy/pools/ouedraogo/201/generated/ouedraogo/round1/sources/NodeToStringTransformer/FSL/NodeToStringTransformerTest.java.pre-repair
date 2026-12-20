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

    /** Simple in‑memory implementation of {@link PropertyContainer} for testing. */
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

    /** Helper to build a literal node. */
    private static Node lit(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /** Helper to build a variable node. payload is a node that yields the key; defaultPart may be null. */
    private static Node var(Node payload, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /** Helper to chain nodes via {@code setNext}. */
    private static void chain(Node... nodes) {
        for (int i = 0; i < nodes.length - 1; i++) {
            nodes[i].setNext(nodes[i + 1]);
        }
    }

    @Test
    public void testTransformLiteralOnly() throws ScanException {
        Node n1 = lit("Hello");
        Node n2 = lit(", ");
        Node n3 = lit("World");
        chain(n1, n2, n3);

        NodeToStringTransformer transformer = new NodeToStringTransformer(n1, new SimplePropertyContainer());
        assertEquals("Hello, World", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromFirstContainer() throws ScanException {
        // ${key} -> value from propertyContainer0
        Node keyNode = lit("myKey");
        Node varNode = var(keyNode, null);
        chain(varNode);

        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("myKey", "myValue");

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("myValue", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromSecondContainer() throws ScanException {
        // ${key} -> value from propertyContainer1 when not present in container0
        Node keyNode = lit("secondKey");
        Node varNode = var(keyNode, null);
        chain(varNode);

        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("secondKey", "secondValue");

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("secondValue", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromSystemProperty() throws ScanException {
        // Set a temporary system property
        String sysKey = "test.sys.prop";
        String sysValue = "sysValue123";
        System.setProperty(sysKey, sysValue);

        try {
            Node keyNode = lit(sysKey);
            Node varNode = var(keyNode, null);
            chain(varNode);

            NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, new SimplePropertyContainer());
            assertEquals(sysValue, transformer.transform());
        } finally {
            System.clearProperty(sysKey);
        }
    }

    @Test
    public void testVariableResolutionFromEnv() throws ScanException {
        // Use an environment variable that is guaranteed to exist (e.g., PATH)
        String envKey = "PATH";
        String envValue = OptionHelper.getEnv(envKey);
        assertNotNull("Environment variable PATH must be present on the test machine", envValue);

        Node keyNode = lit(envKey);
        Node varNode = var(keyNode, null);
        chain(varNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, new SimplePropertyContainer());
        assertEquals(envValue, transformer.transform());
    }

    @Test
    public void testVariableWithDefaultWhenMissing() throws ScanException {
        // ${missingKey:-defaultVal}
        Node keyNode = lit("missingKey");
        Node defaultNode = lit("defaultVal");
        Node varNode = var(keyNode, defaultNode);
        chain(varNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, new SimplePropertyContainer());
        assertEquals("defaultVal", transformer.transform());
    }

    @Test
    public void testVariableUndefinedSuffixWhenMissingAndNoDefault() throws ScanException {
        // ${unknownKey} → unknownKey + UNDEFINED_PROPERTY_SUFFIX
        Node keyNode = lit("unknownKey");
        Node varNode = var(keyNode, null);
        chain(varNode);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, new SimplePropertyContainer());
        String expected = "unknownKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    @Test
    public void testCircularReferenceDetection() {
        // Build a circular reference: ${a} where a → ${b} and b → ${a}
        Node aKey = lit("a");
        Node bKey = lit("b");

        Node varA = var(aKey, null);
        Node varB = var(bKey, null);
        // a's payload is ${b}
        varA.setNext(null);
        varA.payload = varB; // payload is a Node (the key of a is another variable)
        // b's payload is ${a}
        varB.payload = varA;

        // No property containers contain a or b
        NodeToStringTransformer transformer = new NodeToStringTransformer(varA, new SimplePropertyContainer());

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue(msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // The message must contain the two variable expansions in order
            assertTrue(msg.contains("${ ? a}"));
            assertTrue(msg.contains("${ ? b}"));
            assertTrue(msg.contains(" --> "));
        } catch (ScanException e) {
            fail("Unexpected ScanException: " + e.getMessage());
        }
    }

    @Test
    public void testConstructRecursionErrorMessageFormatting() throws Exception {
        // Build a small recursion stack manually and invoke the private method via reflection
        Node keyNode = lit("key");
        Node varNode = var(keyNode, null);
        Stack<Node> stack = new Stack<>();
        stack.push(varNode);
        // simulate a second node on the stack
        Node innerKey = lit("inner");
        Node innerVar = var(innerKey, null);
        stack.push(innerVar);

        // Access private method
        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
        m.setAccessible(true);
        NodeToStringTransformer dummy = new NodeToStringTransformer(varNode, new SimplePropertyContainer());

        String errorMsg = (String) m.invoke(dummy, stack);
        assertTrue(errorMsg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        // Check that both variable representations appear in order
        assertTrue(errorMsg.contains("${key}"));
        assertTrue(errorMsg.contains("${inner}"));
        // Ensure the arrow separator appears exactly once
        assertEquals(1, errorMsg.split("-->").length - 1);
        assertTrue(errorMsg.endsWith("]"));
    }

    @Test
    public void testVariableNodeValueHelperWithNestedVariable() throws Exception {
        // Build payload: variable node whose payload is another variable node
        Node innerKey = lit("innerKey");
        Node innerVar = var(innerKey, null); // ${innerKey}
        Node outerKey = innerVar; // payload of outer variable
        Node outerVar = var(outerKey, null); // ${${innerKey}}

        // Access private method variableNodeValue
        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        NodeToStringTransformer dummy = new NodeToStringTransformer(outerVar, new SimplePropertyContainer());

        String result = (String) m.invoke(dummy, outerVar);
        // Expected: " ? " + inner variable value (which is "? innerKey")
        assertEquals(" ?  ? innerKey", result);
    }

    @Test
    public void testEqualNodesLogic() throws Exception {
        // Create two nodes that are logically equal (same type, payload, defaultPart)
        Node payload1 = lit("payload");
        Node default1 = lit("def");
        Node n1 = new Node(Node.Type.VARIABLE, payload1, default1);

        Node payload2 = lit("payload");
        Node default2 = lit("def");
        Node n2 = new Node(Node.Type.VARIABLE, payload2, default2);

        // Access private method equalNodes
        java.lang.reflect.Method eqMethod = NodeToStringTransformer.class
                .getDeclaredMethod("equalNodes", Node.class, Node.class);
        eqMethod.setAccessible(true);
        NodeToStringTransformer dummy = new NodeToStringTransformer(n1, new SimplePropertyContainer());

        boolean equal = (boolean) eqMethod.invoke(dummy, n1, n2);
        assertTrue(equal);
    }

    @Test
    public void testSubstituteVariableStaticMethod() throws ScanException {
        // Verify that the public static convenience method works end‑to‑end.
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("name", "John");
        String input = "Hello ${name}!";
        String result = NodeToStringTransformer.substituteVariable(input, pc, null);
        assertEquals("Hello John!", result);
    }

    @Test
    public void testComplexChainWithLiteralsAndVariables() throws ScanException {
        // Build: "Start-" + ${var1} + "-Mid-" + ${var2:-def} + "-End"
        Node startLit = lit("Start-");
        Node var1Key = lit("var1");
        Node var1 = var(var1Key, null);
        Node midLit = lit("-Mid-");
        Node var2Key = lit("var2");
        Node var2Default = lit("def");
        Node var2 = var(var2Key, var2Default);
        Node endLit = lit("-End");

        chain(startLit, var1, midLit, var2, endLit);

        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("var1", "V1Value");
        // var2 is intentionally missing to trigger default

        NodeToStringTransformer transformer = new NodeToStringTransformer(startLit, pc);
        String expected = "Start-V1Value-Mid-def-End";
        assertEquals(expected, transformer.transform());
    }
}
