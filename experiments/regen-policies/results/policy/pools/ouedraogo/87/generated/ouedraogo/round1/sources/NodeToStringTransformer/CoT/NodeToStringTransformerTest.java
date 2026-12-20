package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Test suite for {@link NodeToStringTransformer}.
 *
 * <p>This file follows the steps required in the task description:
 * <ul>
 *   <li>List of public methods (including constructors)</li>
 *   <li>Basic test cases for each public method</li>
 *   <li>Identification of edge‑cases / exception scenarios</li>
 *   <li>Targeted tests for those edge‑cases</li>
 *   <li>All tests merged into a single JUnit‑4 test class</li>
 * </ul>
 */
public class NodeToStringTransformerTest {

    /** --------------------------------------------------------------------
     *  Public API of {@link NodeToStringTransformer}
     *  --------------------------------------------------------------------
     *  Constructors
     *  --------------------------------------------------------------------
     *  {@code public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0,
     *                                         PropertyContainer propertyContainer1)}
     *
     *  {@code public NodeToStringTransformer(Node node, PropertyContainer propertyContainer0)}
     *
     *  --------------------------------------------------------------------
     *  Static methods
     *  --------------------------------------------------------------------
     *  {@code public static String substituteVariable(String input,
     *                                                PropertyContainer pc0,
     *                                                PropertyContainer pc1) throws ScanException}
     *
     *  --------------------------------------------------------------------
     *  Instance methods
     *  --------------------------------------------------------------------
     *  {@code public String transform() throws ScanException}
     *
     *  --------------------------------------------------------------------
     */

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

    private SimplePropertyContainer pc0;
    private SimplePropertyContainer pc1;
    private String originalSysProp;

    @Before
    public void setUp() {
        pc0 = new SimplePropertyContainer();
        pc1 = new SimplePropertyContainer();
        // preserve a system property that might be used by the tests
        originalSysProp = System.getProperty("test.sys.prop");
    }

    @After
    public void tearDown() {
        // restore the original system property (if any)
        if (originalSysProp != null) {
            System.setProperty("test.sys.prop", originalSysProp);
        } else {
            System.clearProperty("test.sys.prop");
        }
    }

    /** --------------------------------------------------------------
     *  1. Basic functionality tests – literals and simple variables
     *  -------------------------------------------------------------- */
    @Test
    public void testTransformLiteralOnly() throws ScanException {
        Node literal = new Node(Node.Type.LITERAL, "Hello World");
        NodeToStringTransformer t = new NodeToStringTransformer(literal, pc0);
        assertEquals("Hello World", t.transform());
    }

    @Test
    public void testTransformSimpleVariableFoundInFirstContainer() throws ScanException {
        pc0.addSubstitutionProperty("name", "Logback");
        // ${name}  -> variable node whose payload is a literal node "name"
        Node keyNode = new Node(Node.Type.LITERAL, "name");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer t = new NodeToStringTransformer(varNode, pc0);
        assertEquals("Logback", t.transform());
    }

    @Test
    public void testTransformVariableNotFoundUsesUndefinedSuffix() throws ScanException {
        Node keyNode = new Node(Node.Type.LITERAL, "missingKey");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode);
        NodeToStringTransformer t = new NodeToStringTransformer(varNode, pc0);
        String expected = "missingKey" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX;
        assertEquals(expected, t.transform());
    }

    @Test
    public void testTransformVariableWithDefaultPart() throws ScanException {
        // ${unknown:-defaultValue}
        Node keyNode = new Node(Node.Type.LITERAL, "unknown");
        Node defaultNode = new Node(Node.Type.LITERAL, "defaultValue");
        Node varNode = new Node(Node.Type.VARIABLE, keyNode, defaultNode);
        NodeToStringTransformer t = new NodeToStringTransformer(varNode, pc0);
        assertEquals("defaultValue", t.transform());
    }

    /** --------------------------------------------------------------
     *  2. Lookup order tests (pc0 → pc1 → system → env)
     *  -------------------------------------------------------------- */
    @Test
    public void testLookupOrder_Pc0First() throws ScanException {
        pc0.addSubstitutionProperty("key", "fromPc0");
        pc1.addSubstitutionProperty("key", "fromPc1");
        System.setProperty("key", "fromSys");

        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "key"));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0, pc1);
        assertEquals("fromPc0", t.transform());
    }

    @Test
    public void testLookupOrder_Pc1WhenPc0Missing() throws ScanException {
        pc1.addSubstitutionProperty("key", "fromPc1");
        System.setProperty("key", "fromSys");

        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "key"));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0, pc1);
        assertEquals("fromPc1", t.transform());
    }

    @Test
    public void testLookupOrder_SystemWhenContainersMissing() throws ScanException {
        System.setProperty("key", "fromSys");
        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "key"));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0, pc1);
        assertEquals("fromSys", t.transform());
    }

    @Test
    public void testLookupOrder_EnvironmentFallback() throws ScanException {
        // Assuming an environment variable named "PATH" exists on every system.
        // We use a variable that is unlikely to exist in pc0/pc1 or system props.
        String envVar = "PATH";
        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, envVar));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0, pc1);
        String result = t.transform();
        // The result must be the same as OptionHelper.getEnv("PATH")
        assertEquals(OptionHelper.getEnv(envVar), result);
    }

    /** --------------------------------------------------------------
     *  3. Nested variable resolution
     *  -------------------------------------------------------------- */
    @Test
    public void testNestedVariableResolution() throws ScanException {
        // pc0: outer -> "${inner}"
        // pc0: inner -> "final"
        pc0.addSubstitutionProperty("outer", "${inner}");
        pc0.addSubstitutionProperty("inner", "final");

        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "outer"));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0);
        assertEquals("final", t.transform());
    }

    /** --------------------------------------------------------------
     *  4. Circular reference detection
     *  -------------------------------------------------------------- */
    @Test
    public void testCircularReferenceDetection() {
        // pc0: a -> "${a}"
        pc0.addSubstitutionProperty("a", "${a}");

        Node var = new Node(Node.Type.VARIABLE,
                new Node(Node.Type.LITERAL, "a"));
        NodeToStringTransformer t = new NodeToStringTransformer(var, pc0);
        try {
            t.transform();
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        } catch (ScanException e) {
            fail("Unexpected ScanException: " + e.getMessage());
        }
    }

    /** --------------------------------------------------------------
     *  5. Static convenience method {@code substituteVariable}
     *  -------------------------------------------------------------- */
    @Test
    public void testStaticSubstituteVariable() throws ScanException {
        pc0.addSubstitutionProperty("user", "Alice");
        String result = NodeToStringTransformer.substituteVariable("Hello ${user}!", pc0, null);
        assertEquals("Hello Alice!", result);
    }

    @Test
    public void testStaticSubstituteVariableWithDefault() throws ScanException {
        String result = NodeToStringTransformer.substituteVariable("Value is ${missing:-default}", pc0, null);
        assertEquals("Value is default", result);
    }

    @Test
    public void testStaticSubstituteVariableCircularReference() {
        pc0.addSubstitutionProperty("x", "${x}");
        try {
            NodeToStringTransformer.substituteVariable("${x}", pc0, null);
            fail("Expected IllegalArgumentException for circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        } catch (ScanException e) {
            fail("Unexpected ScanException: " + e.getMessage());
        }
    }

    /** --------------------------------------------------------------
     *  6. Private helper methods are exercised indirectly via public API.
     *     No direct unit tests are written for them, but the above cases
     *     trigger the different branches (e.g., haveVisitedNodeAlready,
     *     constructRecursionErrorMessage, variableNodeValue, etc.).
     *  -------------------------------------------------------------- */
}
