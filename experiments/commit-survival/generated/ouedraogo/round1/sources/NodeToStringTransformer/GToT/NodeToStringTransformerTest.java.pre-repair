package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /** Simple {@link PropertyContainer} implementation used in tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            this.map = map != null ? map : Collections.emptyMap();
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

    /**
     * Helper to build a literal node.
     */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /**
     * Helper to build a variable node.
     *
     * @param key          the variable key (payload)
     * @param defaultPart  optional default part (may be null)
     */
    private Node variable(String key, Node defaultPart) {
        Node payload = literal(key);
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /**
     * Helper to chain nodes via {@code setNext}.
     */
    private void chain(Node... nodes) {
        for (int i = 0; i < nodes.length - 1; i++) {
            nodes[i].setNext(nodes[i + 1]);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC METHOD: transform()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransform_literalOnly() throws ScanException {
        Node n = literal("plain text");
        NodeToStringTransformer t = new NodeToStringTransformer(n, new SimplePropertyContainer(null));
        assertEquals("plain text", t.transform());
    }

    @Test
    public void testTransform_variableFoundInFirstContainer() throws ScanException {
        Node varNode = variable("myKey", null);
        NodeToStringTransformer t = new NodeToStringTransformer(
                varNode,
                new SimplePropertyContainer(Collections.singletonMap("myKey", "valueFromPC0"))
        );
        assertEquals("valueFromPC0", t.transform());
    }

    @Test
    public void testTransform_variableFoundInSecondContainer() throws ScanException {
        Node varNode = variable("myKey", null);
        NodeToStringTransformer t = new NodeToStringTransformer(
                varNode,
                new SimplePropertyContainer(Collections.singletonMap("unused", "x")),
                new SimplePropertyContainer(Collections.singletonMap("myKey", "valueFromPC1"))
        );
        assertEquals("valueFromPC1", t.transform());
    }

    @Test
    public void testTransform_variableUsesDefaultWhenMissing() throws ScanException {
        Node defaultPart = literal("defaultValue");
        Node varNode = variable("missingKey", defaultPart);
        NodeToStringTransformer t = new NodeToStringTransformer(
                varNode,
                new SimplePropertyContainer(null)
        );
        assertEquals("defaultValue", t.transform());
    }

    @Test
    public void testTransform_variableAppendsUndefinedSuffixWhenMissingAndNoDefault() throws ScanException {
        Node varNode = variable("missingKey", null);
        NodeToStringTransformer t = new NodeToStringTransformer(
                varNode,
                new SimplePropertyContainer(null)
        );
        String expected = "missingKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, t.transform());
    }

    @Test
    public void testTransform_mixedLiteralAndVariable() throws ScanException {
        Node lit1 = literal("Hello ");
        Node var = variable("name", literal("World"));
        Node lit2 = literal("!");
        chain(lit1, var, lit2);
        NodeToStringTransformer t = new NodeToStringTransformer(
                lit1,
                new SimplePropertyContainer(Collections.singletonMap("name", "Logback"))
        );
        assertEquals("Hello Logback!", t.transform());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTransform_circularVariableReferenceThrows() throws ScanException {
        // variable ${a} whose value is "${a}"
        Node varNode = variable("a", null);
        // Property container returns a string that itself contains the same variable
        PropertyContainer pc = new SimplePropertyContainer(Collections.singletonMap("a", "${a}"));
        NodeToStringTransformer t = new NodeToStringTransformer(varNode, pc);
        t.transform(); // should throw IllegalArgumentException because of recursion
    }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC STATIC METHOD: substituteVariable(String, PropertyContainer, PropertyContainer) */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubstituteVariable_simpleLiteral() throws ScanException {
        String result = NodeToStringTransformer.substituteVariable("plain", new SimplePropertyContainer(null), null);
        assertEquals("plain", result);
    }

    @Test
    public void testSubstituteVariable_simpleVariableResolution() throws ScanException {
        String input = "${key}";
        PropertyContainer pc = new SimplePropertyContainer(Collections.singletonMap("key", "val"));
        String result = NodeToStringTransformer.substituteVariable(input, pc, null);
        assertEquals("val", result);
    }

    @Test
    public void testSubstituteVariable_variableWithDefault() throws ScanException {
        String input = "${missing:-default}";
        // The parser of the real library interprets ":-" as default separator.
        // To keep the test independent of parser details, we construct the
        // equivalent node chain manually and verify the same result via the
        // public API.
        Node varNode = variable("missing", literal("default"));
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, new SimplePropertyContainer(null));
        assertEquals("default", transformer.transform());

        // Using the static helper should give the same result.
        String result = NodeToStringTransformer.substituteVariable("${missing:-default}", new SimplePropertyContainer(null), null);
        assertEquals("default", result);
    }

    @Test
    public void testSubstituteVariable_nullPropertyContainers() throws ScanException {
        // No property containers – variable should be treated as undefined.
        String result = NodeToStringTransformer.substituteVariable("${undef}", null, null);
        String expected = "undef" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  INTERNAL BEHAVIOUR: lookupKey order (system property)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLookupKey_fallsBackToSystemProperty() throws Exception {
        String sysKey = "sys.prop.test";
        String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);
        try {
            Node varNode = variable(sysKey, null);
            NodeToStringTransformer t = new NodeToStringTransformer(varNode, new SimplePropertyContainer(null));
            assertEquals(sysValue, t.transform());
        } finally {
            System.clearProperty(sysKey);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge Cases for Constructors                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructor_withOnePropertyContainer() throws ScanException {
        Node n = literal("text");
        NodeToStringTransformer t = new NodeToStringTransformer(n, new SimplePropertyContainer(null));
        assertEquals("text", t.transform());
    }

    @Test
    public void testConstructor_nullNodeThrowsNPE() {
        try {
            new NodeToStringTransformer(null, new SimplePropertyContainer(null));
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
