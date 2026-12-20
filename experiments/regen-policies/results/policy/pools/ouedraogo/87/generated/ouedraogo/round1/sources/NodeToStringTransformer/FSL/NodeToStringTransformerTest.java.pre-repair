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
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /** Helper to build a variable node with optional default part. */
    private Node variable(Node keyNode, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, keyNode, defaultPart);
    }

    /** Helper to build a variable node without default part. */
    private Node variable(Node keyNode) {
        return variable(keyNode, null);
    }

    @Test
    public void testTransformLiteralOnly() throws ScanException {
        Node root = literal("plain text");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, new SimplePropertyContainer());
        assertEquals("plain text", transformer.transform());
    }

    @Test
    public void testVariableResolvedFromFirstPropertyContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "Alice");
        Node key = literal("name");
        Node var = variable(key);
        NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0);
        assertEquals("Alice", transformer.transform());
    }

    @Test
    public void testVariableResolvedFromSecondPropertyContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("city", "Paris");
        Node key = literal("city");
        Node var = variable(key);
        NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    @Test
    public void testVariableResolvedFromSystemProperty() throws ScanException {
        // Ensure the system property is set for the duration of the test
        String sysKey = "sysPropTest";
        String sysValue = "systemValue";
        String old = System.getProperty(sysKey);
        System.setProperty(sysKey, sysValue);
        try {
            SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
            Node key = literal(sysKey);
            Node var = variable(key);
            NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0);
            assertEquals(sysValue, transformer.transform());
        } finally {
            // Restore previous value
            if (old != null) {
                System.setProperty(sysKey, old);
            } else {
                System.clearProperty(sysKey);
            }
        }
    }

    @Test
    public void testVariableWithDefaultWhenUndefined() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        Node key = literal("missing");
        Node defaultPart = literal("defaultValue");
        Node var = variable(key, defaultPart);
        NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0);
        assertEquals("defaultValue", transformer.transform());
    }

    @Test
    public void testVariableUndefinedWithoutDefaultAppendsUndefinedSuffix() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        Node key = literal("unknown");
        Node var = variable(key);
        NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0);
        String expected = "unknown" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    @Test
    public void testComplexChainLiteralAndVariable() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("first", "1st");
        pc0.addSubstitutionProperty("second", "2nd");

        // Build: "A" + ${first} + "B" + ${second} + "C"
        Node a = literal("A");
        Node varFirst = variable(literal("first"));
        Node b = literal("B");
        Node varSecond = variable(literal("second"));
        Node c = literal("C");

        // Link the chain
        a.setNext(varFirst);
        varFirst.setNext(b);
        b.setNext(varSecond);
        varSecond.setNext(c);

        NodeToStringTransformer transformer = new NodeToStringTransformer(a, pc0);
        assertEquals("A1stB2ndC", transformer.transform());
    }

    @Test
    public void testCircularReferenceDetection() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        // Property "loop" expands to "${loop}"
        pc0.addSubstitutionProperty("loop", "${loop}");

        Node key = literal("loop");
        Node var = variable(key);
        NodeToStringTransformer transformer = new NodeToStringTransformer(var, pc0);

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue("Message should start with the defined prefix",
                    msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // It should contain the variable name once (no infinite recursion)
            assertTrue(msg.contains("${loop}"));
            // Ensure the message ends with a closing bracket
            assertTrue(msg.endsWith("]"));
        }
    }

    @Test
    public void testVariableNodeValueHelperAndRecursionMessageStructure() throws Exception {
        // Build a nested variable: ${ ${inner} }
        Node innerKey = literal("inner");
        Node innerVar = variable(innerKey);
        Node outerVar = variable(innerVar);

        // Use reflection to invoke the private helpers
        java.lang.reflect.Method variableNodeValueMethod =
                NodeToStringTransformer.class.getDeclaredMethod("variableNodeValue", Node.class);
        variableNodeValueMethod.setAccessible(true);
        java.lang.reflect.Method constructRecursionErrorMessageMethod =
                NodeToStringTransformer.class.getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
        constructRecursionErrorMessageMethod.setAccessible(true);

        // Simulate a recursion stack containing the outer variable node
        Stack<Node> stack = new Stack<>();
        stack.push(outerVar);
        String varValue = (String) variableNodeValueMethod.invoke(new NodeToStringTransformer(null, null), outerVar);
        // For nested variable the helper returns " ? inner"
        assertEquals(" ? inner", varValue);

        // Build a full recursion stack (outer -> inner) and verify the message format
        stack.push(innerVar);
        String errorMsg = (String) constructRecursionErrorMessageMethod.invoke(
                new NodeToStringTransformer(null, null), stack);
        assertTrue(errorMsg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        // Expected pattern: ...${ ? inner} --> ${inner}... (depending on ordering)
        assertTrue(errorMsg.contains("${ ? inner}"));
        assertTrue(errorMsg.contains("${inner}"));
        assertTrue(errorMsg.contains(" --> "));
    }

    @Test
    public void testLookupKeyOrder() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();

        pc0.addSubstitutionProperty("k", "from0");
        pc1.addSubstitutionProperty("k", "from1");
        pc1.addSubstitutionProperty("envKey", "envValue");

        // System property to be used if containers miss
        String sysKey = "sysKey";
        String sysValue = "sysValue";
        String old = System.getProperty(sysKey);
        System.setProperty(sysKey, sysValue);
        try {
            // 1. key found in pc0
            Node var0 = variable(literal("k"));
            NodeToStringTransformer t0 = new NodeToStringTransformer(var0, pc0, pc1);
            assertEquals("from0", t0.transform());

            // 2. key absent in pc0 but present in pc1
            Node var1 = variable(literal("envKey"));
            NodeToStringTransformer t1 = new NodeToStringTransformer(var1, pc0, pc1);
            assertEquals("envValue", t1.transform());

            // 3. key absent in both containers, present as system property
            Node var2 = variable(literal(sysKey));
            NodeToStringTransformer t2 = new NodeToStringTransformer(var2, pc0, pc1);
            assertEquals(sysValue, t2.transform());
        } finally {
            if (old != null) {
                System.setProperty(sysKey, old);
            } else {
                System.clearProperty(sysKey);
            }
        }
    }
}
