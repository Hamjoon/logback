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

/**
 * Comprehensive JUnit‑4 test suite for {@link NodeToStringTransformer}.
 *
 * <p>All tests use only the public API that is present in the source file
 * and the minimal helper classes that are defined in this test file.  No
 * external mocking frameworks are used – a tiny {@code SimplePropertyContainer}
 * implementation supplies the required {@link PropertyContainer}
 * functionality.</p>
 */
public class NodeToStringTransformerTest {

    /** Simple {@link PropertyContainer} implementation based on a {@code Map}. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        SimplePropertyContainer(Map<String, String> initial) {
            if (initial != null) {
                map.putAll(initial);
            }
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }

        void put(String key, String value) {
            map.put(key, value);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the public {@code transform()} method – literal handling   *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_shouldReturnLiteralContent() throws ScanException {
        Node literalNode = new Node(Node.Type.LITERAL, "hello world");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode,
                new SimplePropertyContainer(null));
        assertEquals("hello world", transformer.transform());
    }

    /* --------------------------------------------------------------------- *
     *  Variable resolution – single property container                     *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_resolvesVariableFromFirstContainer() throws ScanException {
        Map<String, String> props = new HashMap<>();
        props.put("user", "Alice");
        PropertyContainer pc0 = new SimplePropertyContainer(props);

        // ${user}
        Node keyNode = new Node(Node.Type.LITERAL, "user");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("Alice", transformer.transform());
    }

    /* --------------------------------------------------------------------- *
     *  Variable resolution – fallback to second container                  *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_usesSecondContainerWhenFirstIsEmpty() throws ScanException {
        PropertyContainer pc0 = new SimplePropertyContainer(new HashMap<>()); // empty
        Map<String, String> props1 = new HashMap<>();
        props1.put("host", "localhost");
        PropertyContainer pc1 = new SimplePropertyContainer(props1);

        // ${host}
        Node keyNode = new Node(Node.Type.LITERAL, "host");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("localhost", transformer.transform());
    }

    /* --------------------------------------------------------------------- *
     *  Variable resolution – system property                               *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_looksUpSystemPropertyWhenNotInContainers() throws ScanException {
        // Ensure the system property is defined for the duration of the test
        final String sysKey = "logback.test.sysprop";
        final String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);
        try {
            PropertyContainer pc0 = new SimplePropertyContainer(new HashMap<>());
            PropertyContainer pc1 = new SimplePropertyContainer(new HashMap<>());

            Node keyNode = new Node(Node.Type.LITERAL, sysKey);
            Node varNode = new Node(Node.Type.VARIABLE, keyNode);
            NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
            assertEquals(sysValue, transformer.transform());
        } finally {
            System.clearProperty(sysKey);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Variable with default value when key is missing                     *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_usesDefaultWhenKeyNotFound() throws ScanException {
        PropertyContainer pc0 = new SimplePropertyContainer(new HashMap<>());

        // ${missing:-defaultValue}
        Node keyNode = new Node(Node.Type.LITERAL, "missing");
        Node defaultNode = new Node(Node.Type.LITERAL, "defaultValue");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode, defaultNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        assertEquals("defaultValue", transformer.transform());
    }

    /* --------------------------------------------------------------------- *
     *  Variable without default – undefined property suffix                *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_appendsUndefinedSuffixWhenNoDefault() throws ScanException {
        PropertyContainer pc0 = new SimplePropertyContainer(new HashMap<>());

        // ${unknown}
        Node keyNode = new Node(Node.Type.LITERAL, "unknown");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0);
        String expected = "unknown" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    /* --------------------------------------------------------------------- *
     *  Test the private helper {@code variableNodeValue} via reflection   *
     * --------------------------------------------------------------------- */

    @Test
    public void variableNodeValue_returnsCorrectStringForLiteralPayload() throws Exception {
        Node payload = new Node(Node.Type.LITERAL, "myKey");
        Node varNode = new Node(Node.Type.VARIABLE, payload);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(null));

        // Use reflection to invoke the private method
        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        String result = (String) m.invoke(transformer, varNode);
        assertEquals("myKey", result);
    }

    @Test
    public void variableNodeValue_returnsEmptyStringWhenPayloadIsNull() throws Exception {
        Node varNode = new Node(Node.Type.VARIABLE, null);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode,
                new SimplePropertyContainer(null));

        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        String result = (String) m.invoke(transformer, varNode);
        assertEquals(CoreConstants.EMPTY_STRING, result);
    }

    @Test
    public void variableNodeValue_handlesNestedVariablePayload() throws Exception {
        // ${${inner}}
        Node innerPayload = new Node(Node.Type.LITERAL, "inner");
        Node innerVar = new Node(Node.Type.VARIABLE, innerPayload);
        Node outerVar = new Node(Node.Type.VARIABLE, innerVar);

        NodeToStringTransformer transformer = new NodeToStringTransformer(outerVar,
                new SimplePropertyContainer(null));

        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("variableNodeValue", Node.class);
        m.setAccessible(true);
        String result = (String) m.invoke(transformer, outerVar);
        // Expected format: " ? inner"
        assertEquals(" ? inner", result);
    }

    /* --------------------------------------------------------------------- *
     *  haveVisitedNodeAlready – detects equal nodes on the stack           *
     * --------------------------------------------------------------------- */

    @Test
    public void haveVisitedNodeAlready_detectsEqualNodeOnStack() throws Exception {
        // Two distinct variable nodes that are structurally equal
        Node key = new Node(Node.Type.LITERAL, "key");
        Node var1 = new Node(Node.Type.VARIABLE, key);
        Node var2 = new Node(Node.Type.VARIABLE, key); // same payload, no default

        NodeToStringTransformer transformer = new NodeToStringTransformer(var1,
                new SimplePropertyContainer(null));

        // Push var1 onto a stack
        Stack<Node> stack = new Stack<>();
        stack.push(var1);

        // Invoke private method
        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("haveVisitedNodeAlready", Node.class, Stack.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(transfomer, var2, stack);
        assertTrue("The second variable node should be recognised as already visited", result);
    }

    /* --------------------------------------------------------------------- *
     *  constructRecursionErrorMessage – format verification                *
     * --------------------------------------------------------------------- */

    @Test
    public void constructRecursionErrorMessage_buildsCorrectMessage() throws Exception {
        // Build a tiny recursion chain: ${a} --> ${b}
        Node aKey = new Node(Node.Type.LITERAL, "a");
        Node bKey = new Node(Node.Type.LITERAL, "b");
        Node varA = new Node(Node.Type.VARIABLE, aKey);
        Node varB = new Node(Node.Type.VARIABLE, bKey);

        // Stack that mimics detection of varA then varB
        Stack<Node> stack = new Stack<>();
        stack.push(varA);
        stack.push(varB);

        NodeToStringTransformer transformer = new NodeToStringTransformer(varA,
                new SimplePropertyContainer(null));

        java.lang.reflect.Method m = NodeToStringTransformer.class
                .getDeclaredMethod("constructRecursionErrorMessage", Stack.class);
        m.setAccessible(true);
        String message = (String) m.invoke(transformer, stack);

        String expectedPrefix = NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED;
        assertTrue(message.startsWith(expectedPrefix));
        assertTrue(message.contains("${a}"));
        assertTrue(message.contains("${b}"));
        assertTrue(message.endsWith("]"));
    }

    /* --------------------------------------------------------------------- *
     *  End‑to‑end test that mixes literals, variables and defaults          *
     * --------------------------------------------------------------------- */

    @Test
    public void transform_mixedLiteralVariableAndDefault() throws ScanException {
        // Build: "User: ${name:-unknown}, Home: ${home}"
        // propertyContainer0 contains home but not name
        Map<String, String> props = new HashMap<>();
        props.put("home", "/home/alice");
        PropertyContainer pc0 = new SimplePropertyContainer(props);

        // Literal part "User: "
        Node literal1 = new Node(Node.Type.LITERAL, "User: ");

        // Variable ${name:-unknown}
        Node nameKey = new Node(Node.Type.LITERAL, "name");
        Node defaultUnknown = new Node(Node.Type.LITERAL, "unknown");
        Node varName = new Node(Node.Type.VARIABLE, nameKey, defaultUnknown);

        // Literal part ", Home: "
        Node literal2 = new Node(Node.Type.LITERAL, ", Home: ");

        // Variable ${home}
        Node homeKey = new Node(Node.Type.LITERAL, "home");
        Node varHome = new Node(Node.Type.VARIABLE, homeKey);

        // Chain them together
        literal1.setNext(varName);
        varName.setNext(literal2);
        literal2.setNext(varHome);

        NodeToStringTransformer transformer = new NodeToStringTransformer(literal1, pc0);
        String result = transformer.transform();
        assertEquals("User: unknown, Home: /home/alice", result);
    }
}
