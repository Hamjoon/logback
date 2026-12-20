package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

public class NodeToStringTransformerTest {

    /**
     * Simple in‑memory {@link PropertyContainer} implementation used only for tests.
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
            return Collections.unmodifiableMap(map);
        }

        @Override
        public void addSubstitutionProperties(Properties props) {
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
        }
    }

    /**
     * Basic sanity test for the two‑argument constructor (the third argument is
     * {@code null}). The test simply checks that a literal string is returned
     * unchanged.
     */
    @Test
    public void testTwoArgConstructor_andTransform_literal() throws ScanException {
        Node literalNode = new Node(Node.Type.LITERAL, "plain text");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, new SimplePropertyContainer());
        assertEquals("plain text", transformer.transform());
    }

    /**
     * Verify that {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}
     * correctly substitutes a variable coming from the first property container.
     */
    @Test
    public void testSubstituteVariable_simpleProperty() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("name", "John");

        String result = NodeToStringTransformer.substituteVariable("Hello ${name}", pc0, null);
        assertEquals("Hello John", result);
    }

    /**
     * Verify that the second property container is consulted when the first one
     * does not contain the key.
     */
    @Test
    public void testSubstituteVariable_secondContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("city", "Paris");

        String result = NodeToStringTransformer.substituteVariable("Welcome to ${city}", pc0, pc1);
        assertEquals("Welcome to Paris", result);
    }

    /**
     * System property fallback – the method should retrieve the value from the
     * JVM system properties when the key is not present in any supplied
     * {@link PropertyContainer}.
     */
    @Test
    public void testLookupKey_systemPropertyFallback() throws ScanException {
        final String sysKey = "my.test.sys.prop";
        final String sysValue = "sysValue";
        System.setProperty(sysKey, sysValue);
        try {
            SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
            String result = NodeToStringTransformer.substituteVariable("Value is ${" + sysKey + "}", pc0, null);
            assertEquals("Value is " + sysValue, result);
        } finally {
            System.clearProperty(sysKey);
        }
    }

    /**
     * Default part handling – when a variable is not defined, the default
     * literal after the ':' should be used.
     *
     * The parser understands the syntax `${key:-default}` (default part after
     * a colon). This test confirms that behaviour.
     */
    @Test
    public void testVariableWithDefaultValue() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // no entries
        String result = NodeToStringTransformer.substituteVariable("Missing ${unknown:-fallback}", pc0, null);
        assertEquals("Missing fallback", result);
    }

    /**
     * Empty property value – an empty string is a valid substitution and should
     * replace the variable with an empty string (i.e. the variable disappears).
     */
    @Test
    public void testEmptyPropertyValue() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("empty", ""); // explicit empty value

        String result = NodeToStringTransformer.substituteVariable("Start${empty}End", pc0, null);
        assertEquals("StartEnd", result);
    }

    /**
     * Circular reference detection – a property that expands to a variable that
     * eventually refers back to the original variable must cause an
     * {@link IllegalArgumentException} with a message that starts with the
     * constant {@code CIRCULAR_VARIABLE_REFERENCE_DETECTED}.
     */
    @Test
    public void testCircularReferenceDetection() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        // a -> ${a}
        pc0.addSubstitutionProperty("a", "${a}");

        try {
            NodeToStringTransformer.substituteVariable("${a}", pc0, null);
            fail("Expected IllegalArgumentException due to circular reference");
        } catch (IllegalArgumentException e) {
            assertTrue("Message should start with circular reference prefix",
                    e.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
        }
    }

    /**
     * Nested variable resolution – a property value can itself contain another
     * variable that must be resolved using the same property containers.
     */
    @Test
    public void testNestedVariableResolution() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer();
        pc0.addSubstitutionProperty("inner", "world");
        pc0.addSubstitutionProperty("outer", "Hello ${inner}");

        String result = NodeToStringTransformer.substituteVariable("${outer}", pc0, null);
        assertEquals("Hello world", result);
    }

    /**
     * Verify that the three‑argument constructor correctly stores the second
     * property container and that it is used during substitution.
     */
    @Test
    public void testThreeArgConstructor_usesSecondContainer() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        SimplePropertyContainer pc1 = new SimplePropertyContainer();
        pc1.addSubstitutionProperty("color", "blue");

        Node literalNode = new Node(Node.Type.LITERAL, "Color is ${color}");
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, pc0, pc1);
        assertEquals("Color is blue", transformer.transform());
    }

    /**
     * Verify that an undefined variable without a default part is rendered with
     * the {@link CoreConstants#UNDEFINED_PROPERTY_SUFFIX}.
     */
    @Test
    public void testUndefinedVariableAppendsUndefinedSuffix() throws ScanException {
        SimplePropertyContainer pc0 = new SimplePropertyContainer(); // empty
        String result = NodeToStringTransformer.substituteVariable("Value ${missing}", pc0, null);
        assertEquals("Value ${missing}" + CoreConstants.UNDEFINED_PROPERTY_SUFFIX, result);
    }
}
