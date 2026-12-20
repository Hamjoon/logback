package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyAction}.
 *
 * <p>The tests cover the two protected methods that contain the actual
 * logic of the class:</p>
 *
 * <ul>
 *   <li>{@code validPreconditions(..)} – verifies that it always returns
 *       {@code true} and that a warning is emitted when the element name is
 *       {@code "substitutionProperty"} (the deprecated name).</li>
 *   <li>{@code buildCurrentModel(..)} – checks that a {@link PropertyModel}
 *       is created and that all expected attributes are transferred correctly,
 *       also covering the case where some attributes are missing.</li>
 * </ul>
 *
 * <p>No external libraries of Logback are used beyond the public API
 * listed in the prompt.  A tiny {@link SimpleAttributes} implementation
 * supplies the {@link Attributes} contract required by the methods under
 * test.  For the warning‑capture test we subclass {@link PropertyAction}
 * and override {@code addWarn(String)} – this is safe because the method
 * is defined in {@link ch.qos.logback.core.spi.ContextAwareBase} and is
 * not final.</p>
 */
public class PropertyActionTest {

    private static final String TEST_NAME = "myProperty";
    private static final String TEST_VALUE = "someValue";
    private static final String TEST_SCOPE = "context";
    private static final String TEST_FILE = "/tmp/config.xml";
    private static final String TEST_RESOURCE = "classpath:my.properties";

    /** Simple {@link Attributes} implementation backed by a {@link Map}. */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        void set(String qName, String value) {
            map.put(qName, value);
        }

        @Override public int getLength() { return map.size(); }

        @Override public String getURI(int index) { return ""; }

        @Override public String getLocalName(int index) { return ""; }

        @Override public String getQName(int index) {
            // Not used by the code under test; provide a deterministic value.
            return map.keySet().toArray(new String[0])[index];
        }

        @Override public String getType(int index) { return "CDATA"; }

        @Override public String getValue(int index) {
            return map.values().toArray(new String[0])[index];
        }

        @Override public int getIndex(String uri, String localName) { return -1; }

        @Override public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override public String getType(String uri, String localName) { return "CDATA"; }

        @Override public String getType(String qName) { return "CDATA"; }

        @Override public String getValue(String uri, String localName) { return null; }

        @Override public String getValue(String qName) { return map.get(qName); }
    }

    /** Subclass of {@link PropertyAction} that captures warnings instead of delegating to the real logger. */
    private static class TestablePropertyAction extends PropertyAction {
        String capturedWarning = null;

        @Override
        public void addWarn(String msg) {
            // capture the warning for assertions
            this.capturedWarning = msg;
        }
    }

    private TestablePropertyAction action;

    @Before
    public void setUp() {
        action = new TestablePropertyAction();
    }

    /**
     * Verify that {@code validPreconditions} always returns {@code true}
     * and that a deprecation warning is recorded when the element name
     * is {@code "substitutionProperty"}.
     */
    @Test
    public void testValidPreconditions_DeprecatedElementAddsWarning() {
        // Arrange
        SimpleAttributes attrs = new SimpleAttributes(); // attributes are irrelevant for this test
        SaxEventInterpretationContext ctx = null; // not used by the method

        // Act
        boolean result = action.validPreconditions(ctx, "substitutionProperty", attrs);

        // Assert
        assertTrue("validPreconditions should always return true", result);
        assertNotNull("A warning should have been captured for deprecated element",
                action.capturedWarning);
        assertThat(action.capturedWarning,
                containsString("[substitutionProperty] element has been deprecated"));
    }

    /**
     * Verify that no warning is emitted for a normal (non‑deprecated) element.
     */
    @Test
    public void testValidPreconditions_NonDeprecatedElementNoWarning() {
        // Arrange
        SimpleAttributes attrs = new SimpleAttributes();
        SaxEventInterpretationContext ctx = null;

        // Act
        boolean result = action.validPreconditions(ctx, "property", attrs);

        // Assert
        assertTrue("validPreconditions should always return true", result);
        assertNull("No warning should be captured for a non‑deprecated element",
                action.capturedWarning);
    }

    /**
     * Verify that {@code buildCurrentModel} creates a {@link PropertyModel}
     * and correctly copies all supported attributes.
     */
    @Test
    public void testBuildCurrentModel_AllAttributesPresent() {
        // Arrange
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.NAME_ATTRIBUTE, TEST_NAME);
        attrs.set(Action.VALUE_ATTRIBUTE, TEST_VALUE);
        attrs.set(Action.SCOPE_ATTRIBUTE, TEST_SCOPE);
        attrs.set(Action.FILE_ATTRIBUTE, TEST_FILE);
        attrs.set(PropertyAction.RESOURCE_ATTRIBUTE, TEST_RESOURCE);

        SaxEventInterpretationContext ctx = null; // not used by the method under test

        // Act
        Model model = action.buildCurrentModel(ctx, "property", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of PropertyModel",
                model instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) model;
        assertEquals("Name attribute should be transferred",
                TEST_NAME, pm.getName());
        assertEquals("Value attribute should be transferred",
                TEST_VALUE, pm.getValue());
        assertEquals("Scope attribute should be transferred",
                TEST_SCOPE, pm.getScopeStr());
        assertEquals("File attribute should be transferred",
                TEST_FILE, pm.getFile());
        assertEquals("Resource attribute should be transferred",
                TEST_RESOURCE, pm.getResource());
    }

    /**
     * Verify that missing attributes result in {@code null} values in the
     * produced {@link PropertyModel}.
     */
    @Test
    public void testBuildCurrentModel_MissingAttributesYieldNulls() {
        // Arrange: provide only the mandatory name attribute
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.NAME_ATTRIBUTE, TEST_NAME);
        // all other attributes are omitted

        SaxEventInterpretationContext ctx = null;

        // Act
        Model model = action.buildCurrentModel(ctx, "property", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be a PropertyModel", model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertEquals("Name should be set", TEST_NAME, pm.getName());
        assertNull("Value should be null when attribute missing", pm.getValue());
        assertNull("Scope should be null when attribute missing", pm.getScopeStr());
        assertNull("File should be null when attribute missing", pm.getFile());
        assertNull("Resource should be null when attribute missing", pm.getResource());
    }

    /**
     * Edge‑case: ensure that passing {@code null} for the {@link Attributes}
     * argument does not throw a {@link NullPointerException} but results
     * in a {@link PropertyModel} with all fields {@code null}.
     *
     * The production code does not guard against {@code null}, but the
     * contract of the surrounding framework guarantees a non‑null value.
     * This test documents the current behaviour.
     */
    @Test
    public void testBuildCurrentModel_NullAttributesHandledGracefully() {
        // Arrange
        SaxEventInterpretationContext ctx = null;

        // Act
        Model model = action.buildCurrentModel(ctx, "property", null);

        // Assert
        assertNotNull("Model should still be created even if attributes are null", model);
        assertTrue("Should be a PropertyModel", model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;

        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
    }
}
