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

    /**
     * Simple concrete implementation of {@link PropertyContainer} used only for testing.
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
        public java.util.Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    // -------------------------------------------------------------------------
    // Public method signatures (extracted from the source)
    // -------------------------------------------------------------------------
    // 1. public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0,
    //                                   PropertyContainer propertyContainer1)
    // 2. public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0)
    // 3. public static String substituteVariable(String input,
    //                                            PropertyContainer pc0,
    //                                            PropertyContainer pc1) throws ScanException
    // 4. public String transform() throws ScanException

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testLiteralNodeTransform() throws ScanException {
        Node literal = new Node(Node.Type.LITERAL, "hello world");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literal,
                new SimplePropertyContainer());
        assertEquals("hello world", transformer.transform());
    }

    @Test
    public void testVariableNodeTransformWithProperty() throws ScanException {
        // ${name}
        Node keyNode = new Node(Node.Type.LITERAL, "name");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("name", "Logback");
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("Logback", transformer.transform());
    }

    @Test
    public void testVariableNodeWithDefaultValue() throws ScanException {
        // ${missing:-default}
        Node keyNode = new Node(Node.Type.LITERAL, "missing");
        Node defaultNode = new Node(Node.Type.LITERAL, "default");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode, defaultNode);
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("default", transformer.transform());
    }

    @Test
    public void testVariableNodeUndefinedUsesUndefinedSuffix() throws ScanException {
        // ${unknown}
        Node keyNode = new Node(Node.Type.LITERAL, "unknown");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        String expected = "unknown" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, transformer.transform());
    }

    @Test
    public void testSubstituteVariableStaticMethod() throws ScanException {
        // Input string contains a literal and a variable
        String input = "User:${user}";
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("user", "alice");
        String result = NodeToStringTransformer.substituteVariable(input, pc, null);
        assertEquals("User:alice", result);
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testCircularReferenceThrowsIllegalArgumentException() throws ScanException {
        // property "loop" resolves to "${loop}"
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("loop", "${loop}");

        Node keyNode = new Node(Node.Type.LITERAL, "loop");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to circular variable reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
            assertTrue(e.getMessage().contains("${loop}"));
        }
    }

    @Test
    public void testLookupFallsBackToSystemProperty() throws ScanException {
        String sysKey = "sys.property.test";
        String sysValue = "systemValue";
        System.setProperty(sysKey, sysValue);

        // No value in any PropertyContainer
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        SimplePropertyContainer pc1 = new SimplePropertyContainer();

        Node keyNode = new Node(Node.Type.LITERAL, sysKey);
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals(sysValue, transformer.transform());

        // Clean up the system property to avoid side effects
        System.clearProperty(sysKey);
    }

    @Test
    public void testLookupFallsBackToSecondPropertyContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("secondKey", "secondValue");

        Node keyNode = new Node(Node.Type.LITERAL, "secondKey");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc0, pc1);
        assertEquals("secondValue", transformer.transform());
    }

    @Test
    public void testVariableNodeWithEmptyDefaultLiteralIsValid() throws ScanException {
        // ${missing:-}
        Node keyNode = new Node(Node.Type.LITERAL, "missing");
        Node emptyDefault = new Node(Node.Type.LITERAL, ""); // empty string as default
        Node varNode = new Node(Node.Type.VARIABLE, keyNode, emptyDefault);
        SimplePropertyContainer pc = new SimplePropertyContainer(); // empty
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        assertEquals("", transformer.transform());
    }

    @Test
    public void testMultipleNodesChain() throws ScanException {
        // "prefix-${var}-suffix"
        Node literalPrefix = new Node(Node.Type.LITERAL, "prefix-");
        Node keyNode = new Node(Node.Type.LITERAL, "var");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        Node literalSuffix = new Node(Node.Type.LITERAL, "-suffix");

        // Chain them: prefix -> var -> suffix
        literalPrefix.setNext(varNode);
        varNode.setNext(literalSuffix);

        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("var", "VALUE");

        NodeToStringTransformer transformer = new NodeToStringTransformer(literalPrefix, pc);
        assertEquals("prefix-VALUE-suffix", transformer.transform());
    }

    @Test
    public void testVariableNodePayloadNullHandledGracefully() throws ScanException {
        // Construct a variable node whose payload is null (should be treated as empty string)
        Node varNode = new Node(Node.Type.VARIABLE, null);
        SimplePropertyContainer pc = new SimplePropertyContainer(); // no properties
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);
        // Since the key resolves to empty string, lookup returns null → undefined suffix
        String expected = CoreConstants.UNDEFINED_PROPERTY_SUFFIX; // key is empty string
        assertEquals(expected, transformer.transform());
    }

    // -------------------------------------------------------------------------
    // Helper method to ensure stack recursion detection works with nested variables
    // -------------------------------------------------------------------------

    @Test
    public void testNestedVariableRecursionDetection() throws ScanException {
        // a -> ${b}, b -> ${a}
        SimplePropertyContainer pc = new SimplePropertyContainer();
        pc.addSubstitutionProperty("a", "${b}");
        pc.addSubstitutionProperty("b", "${a}");

        Node keyNode = new Node(Node.Type.LITERAL, "a");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer transformer = new NodeToStringTransformer(varNode, pc);

        try {
            transformer.transform();
            fail("Expected IllegalArgumentException due to nested circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        }
    }
}
