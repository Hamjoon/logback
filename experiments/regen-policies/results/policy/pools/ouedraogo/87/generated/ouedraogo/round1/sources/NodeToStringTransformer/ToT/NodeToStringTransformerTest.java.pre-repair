package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /**
     * Simple in‑memory implementation of {@link PropertyContainer} for testing.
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

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
        }
    }

    /**
     * Helper that builds a literal node chain.
     */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /**
     * Helper that builds a variable node with a literal key.
     */
    private Node variable(String key) {
        Node payload = literal(key);
        return new Node(Node.Type.VARIABLE, payload);
    }

    /**
     * Helper that builds a variable node with a literal key and a default part.
     */
    private Node variableWithDefault(String key, String defaultValue) {
        Node payload = literal(key);
        Node defaultPart = literal(defaultValue);
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    @Test
    public void testTransformLiteralOnly() throws Exception {
        Node root = literal("Hello World");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root,
                new SimplePropertyContainer());
        assertEquals("Hello World", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromFirstContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "Alice");

        Node root = variable("name");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("Alice", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromSecondContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("city", "Paris");

        Node root = variable("city");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0, pc1);
        assertEquals("Paris", transformer.transform());
    }

    @Test
    public void testVariableResolutionFromSystemProperty() throws Exception {
        String sysKey = "my.sys.prop";
        String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);

        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node root = variable(sysKey);
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals(sysValue, transformer.transform());

        // clean up
        System.clearProperty(sysKey);
    }

    @Test
    public void testVariableWithDefaultWhenMissing() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node root = variableWithDefault("missingKey", "defaultVal");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        assertEquals("defaultVal", transformer.transform());
    }

    @Test
    public void testVariableWithoutDefaultProducesUndefinedSuffix() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty

        Node root = variable("unknown");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);
        String expected = "unknown" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    @Test
    public void testCircularReferenceDetectionViaPropertyValue() {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        // property value refers to itself -> recursion
        pc0.addSubstitutionProperty("loop", "${loop}");

        Node root = variable("loop");
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, pc0);

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // The message should contain the offending variable expression
            assertTrue(e.getMessage().contains("${loop}"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testStaticSubstituteVariableConvenienceMethod() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("greeting", "Hello");
        pc0.addSubstitutionProperty("name", "Bob");

        String input = "${greeting}, ${name}!";
        String result = NodeToStringTransformer.substituteVariable(input, pc0);
        assertEquals("Hello, Bob!", result);
    }

    @Test
    public void testRecursionErrorMessageFormatting() throws Exception {
        // Build a node chain that will cause recursion detection without relying on parsing.
        // Outer variable ${x}
        Node innerVar = variable("x"); // payload is literal "x"
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar); // payload points to innerVar

        // Force recursion by manually pushing outerVar onto the stack and then calling
        // compileNode on outerVar again.
        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar, new SimplePropertyContainer());

        // Access private methods via reflection
        try {
            java.lang.reflect.Method compileNode = NodeToStringTransformer.class
                    .getDeclaredMethod("compileNode", Node.class, StringBuilder.class, Stack.class);
            compileNode.setAccessible(true);

            java.lang.reflect.Method constructRecursionErrorMessage = NodeToStringTransformer.class
                    .getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
            constructRecursionErrorMessage.setAccessible(true);

            Stack<Node> stack = new Stack<>();
            stack.push(outerVar); // simulate that outerVar is already on the stack

            // The second call should detect recursion and throw
            try {
                compileNode.invoke(transformer, outerVar, new StringBuilder(), stack);
                fail("Expected IllegalArgumentException due to recursion");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                assertTrue(cause instanceof IllegalArgumentException);
                String msg = cause.getMessage();
                assertTrue(msg.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
                // Verify that the constructed message contains the correct variable representation
                // using the private helper
                String constructed = (String) constructRecursionErrorMessage.invoke(transformer, stack);
                assertTrue(constructed.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
                assertTrue(constructed.contains("${ ?  }")); // inner representation from variableNodeValue
            }
        } catch (Exception reflectionEx) {
            fail("Reflection failed: " + reflectionEx);
        }
    }

    @Test
    public void testEqualNodesAndhaveVisitedNodeAlreadyLogic() throws Exception {
        Node literalA = literal("A");
        Node literalB = literal("B");
        Node varA = variable("A");
        Node varA2 = variable("A"); // separate instance but logically equal

        NodeToStringTransformer transformer = new NodeToStringTransformer(literalA, new SimplePropertyContainer());

        // Access private methods via reflection
        java.lang.reflect.Method equalNodes = NodeToStringTransformer.class
                .getDeclaredMethod("equalNodes", Node.class, Node.class);
        equalNodes.setAccessible(true);
        java.lang.reflect.Method haveVisited = NodeToStringTransformer.class
                .getDeclaredMethod("haveVisitedNodeAlready", Node.class, Stack.class);
        haveVisited.setAccessible(true);

        // equalNodes should say true for varA and varA2
        Boolean eq = (Boolean) equalNodes.invoke(transformer, varA, varA2);
        assertTrue(eq);

        // haveVisitedNodeAlready should be false initially
        Stack<Node> stack = new Stack<>();
        Boolean visited = (Boolean) haveVisited.invoke(transformer, varA, stack);
        assertFalse(visited);

        // push varA onto stack and test again
        stack.push(varA);
        visited = (Boolean) haveVisited.invoke(transformer, varA2, stack);
        assertTrue(visited);
    }
}
