package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /**
     * Simple in‑memory implementation of {@link PropertyContainer} used only for tests.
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

    @Test
    public void testTransformLiteralOnly() throws Exception {
        String input = "plain literal text";
        String result = NodeToStringTransformer.substituteVariable(
                input,
                new SimplePropertyContainer(),
                null);
        assertEquals("plain literal text", result);
    }

    @Test
    public void testVariableLookupInFirstPropertyContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("foo", "bar");

        String result = NodeToStringTransformer.substituteVariable(
                "${foo}",
                pc0,
                null);
        assertEquals("bar", result);
    }

    @Test
    public void testVariableLookupInSecondPropertyContainer() throws Exception {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("baz", "qux");

        String result = NodeToStringTransformer.substituteVariable(
                "${baz}",
                pc0,
                pc1);
        assertEquals("qux", result);
    }

    @Test
    public void testSystemPropertyLookupWhenNotInContainers() throws Exception {
        String key = "logback.test.sys.prop";
        String value = "systemValue";
        System.setProperty(key, value);
        try {
            String result = NodeToStringTransformer.substituteVariable(
                    "${" + key + "}",
                    new SimplePropertyContainer(),
                    null);
            assertEquals(value, result);
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    public void testDefaultValueWhenKeyIsMissing() throws Exception {
        String input = "${missingKey:-defaultValue}";
        String result = NodeToStringTransformer.substituteVariable(
                input,
                new SimplePropertyContainer(),
                null);
        assertEquals("defaultValue", result);
    }

    @Test
    public void testUndefinedPropertySuffixWhenNoDefaultProvided() throws Exception {
        String input = "${unknownKey}";
        String result = NodeToStringTransformer.substituteVariable(
                input,
                new SimplePropertyContainer(),
                null);
        assertEquals("unknownKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX, result);
    }

    @Test
    public void testCircularReferenceDetectionThrowsIllegalArgumentException() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        // a -> ${a}
        pc.addSubstitutionProperty("a", "${a}");

        try {
            NodeToStringTransformer.substituteVariable("${a}", pc, null);
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            // Verify that the message starts with the constant prefix
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            // Verify that the offending variable appears in the message
            assertThat(e.getMessage(), Matchers.containsString("${a}"));
        }
    }

    @Test
    public void testVariableNodeValue_PrivateMethod() throws Exception {
        // Access the private method via reflection
        Method variableNodeValueMethod = NodeToStringTransformer.class
                .getDeclaredMethod("variableNodeValue", Node.class);
        variableNodeValueMethod.setAccessible(true);

        NodeToStringTransformer transformer = new NodeToStringTransformer(
                new Node(Node.Type.LITERAL, "dummy"), // dummy node, never used
                new SimplePropertyContainer());

        // Case 1: payload == null -> should return EMPTY_STRING
        Node varNodeNull = new Node(Node.Type.VARIABLE, null);
        String resultNull = (String) variableNodeValueMethod.invoke(transformer, varNodeNull);
        assertEquals(CoreConstants.EMPTY_STRING, resultNull);

        // Case 2: payload is a literal node
        Node payloadLiteral = new Node(Node.Type.LITERAL, "literalPayload");
        Node varNodeLiteral = new Node(Node.Type.VARIABLE, payloadLiteral);
        String resultLiteral = (String) variableNodeValueMethod.invoke(transformer, varNodeLiteral);
        assertEquals("literalPayload", resultLiteral);

        // Case 3: payload is another variable node (nested)
        Node innerPayload = new Node(Node.Type.LITERAL, "inner");
        Node innerVar = new Node(Node.Type.VARIABLE, innerPayload);
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);
        String resultNested = (String) variableNodeValueMethod.invoke(transformer, outerVar);
        assertEquals(" ? inner", resultNested);
    }

    @Test
    public void testConstructRecursionErrorMessageFormatting() throws Exception {
        Method constructErrorMethod = NodeToStringTransformer.class
                .getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
        constructErrorMethod.setAccessible(true);

        NodeToStringTransformer transformer = new NodeToStringTransformer(
                new Node(Node.Type.LITERAL, "dummy"),
                new SimplePropertyContainer());

        // Build two variable nodes that will appear in the recursion stack
        Node payloadX = new Node(Node.Type.LITERAL, "X");
        Node varX = new Node(Node.Type.VARIABLE, payloadX);

        Node payloadY = new Node(Node.Type.LITERAL, "Y");
        Node varY = new Node(Node.Type.VARIABLE, payloadY);

        Stack<Node> stack = new Stack<>();
        stack.push(varX);
        stack.push(varY);

        String errorMessage = (String) constructErrorMethod.invoke(transformer, stack);

        // Expected format: CIRCULAR_VARIABLE_REFERENCE_DETECTED${X} --> ${Y}]
        assertTrue(errorMessage.startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        assertThat(errorMessage, Matchers.containsString("${X}"));
        assertThat(errorMessage, Matchers.containsString("${Y}"));
        assertThat(errorMessage, Matchers.containsString(" --> "));
        assertTrue(errorMessage.endsWith("]"));
    }

    @Test
    public void testStaticSubstituteVariableConvenienceMethod() throws Exception {
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("key", "value");

        // The static method should delegate to the instance logic
        String result = NodeToStringTransformer.substituteVariable("${key}", pc, null);
        assertEquals("value", result);
    }
}
