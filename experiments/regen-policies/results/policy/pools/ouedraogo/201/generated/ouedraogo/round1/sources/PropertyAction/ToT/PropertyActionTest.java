package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour of {@code validPreconditions} – return value and deprecation warning.</li>
 *   <li>Correct construction of a {@link PropertyModel} by {@code buildCurrentModel}
 *       for both fully‑specified and missing attribute scenarios.</li>
 * </ul>
 *
 * No library classes are mocked except for the {@link SaxEventInterpretationContext}
 * (which is not used by the methods under test).  All other objects are real
 * instances created through their public constructors.
 */
public class PropertyActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link PropertyAction}
     * accessible for testing and captures any warning messages emitted via
     * {@link ContextAwareBase#addWarn(String)}.
     */
    private static class TestablePropertyAction extends PropertyAction {
        private String warnedMessage = null;

        @Override
        public void addWarn(String msg) {
            // Capture the warning instead of delegating to the real StatusManager.
            warnedMessage = msg;
        }

        public String getWarnedMessage() {
            return warnedMessage;
        }

        /** Expose the protected {@code buildCurrentModel} for tests. */
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        /** Expose the protected {@code validPreconditions} for tests. */
        public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Verify that {@code validPreconditions} always returns {@code true}
     * and that a deprecation warning is logged when the element name is
     * {@code substitutionProperty}.
     */
    @Test
    public void testValidPreconditions_deprecatedElement_logsWarning() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = new AttributesImpl(); // empty – not used by the method

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "substitutionProperty", attrs);

        // Assert
        assertTrue("validPreconditions must always return true", result);
        assertNotNull("A deprecation warning should have been recorded", action.getWarnedMessage());
        assertThat(action.getWarnedMessage(),
                containsString("[substitutionProperty] element has been deprecated"));
    }

    /**
     * Verify that no warning is emitted for a normal (non‑deprecated) element name.
     */
    @Test
    public void testValidPreconditions_regularElement_noWarning() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretContext.class);
        Attributes attrs = new AttributesImpl();

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "property", attrs);

        // Assert
        assertTrue("validPreconditions must always return true", result);
        assertNull("No warning should be recorded for non‑deprecated elements", action.getWarnedMessage());
    }

    /**
     * Helper to create an {@link Attributes} instance populated with the given
     * name/value pairs.  The constants used for attribute names come from the
     * {@link Action} base class.
     */
    private Attributes createAttributes(String... nameValuePairs) {
        AttributesImpl impl = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            impl.addAttribute("", "", name, "CDATA", value);
        }
        return impl;
    }

    /**
     * Verify that a fully‑specified set of attributes results in a
     * {@link PropertyModel} with the corresponding fields populated.
     */
    @Test
    public void testBuildCurrentModel_allAttributesSet() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        Attributes attrs = createAttributes(
                Action.NAME_ATTRIBUTE, "myProp",
                Action.VALUE_ATTRIBUTE, "myValue",
                Action.FILE_ATTRIBUTE, "/tmp/config.properties",
                PropertyAction.RESOURCE_ATTRIBUTE, "classpath:default.properties",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "property", attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("/tmp/config.properties", propModel.getFile());
        assertEquals("classpath:default.properties", propModel.getResource());
        assertEquals("context", propModel.getScopeStr());
    }

    /**
     * Verify that when no attributes are supplied, all fields of the created
     * {@link PropertyModel} are {@code null}.
     */
    @Test
    public void testBuildCurrentModel_missingAttributes() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes emptyAttrs = new AttributesImpl(); // no attributes at all

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "property", emptyAttrs);

        // Assert
        assertNotNull("Model must not be null even when attributes are missing", model);
        assertTrue("Model should still be a PropertyModel", model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        assertNull("Name should be null when not provided", propModel.getName());
        assertNull("Value should be null when not provided", propModel.getValue());
        assertNull("File should be null when not provided", propModel.getFile());
        assertNull("Resource should be null when not provided", propModel.getResource());
        assertNull("Scope should be null when not provided", propModel.getScopeStr());
    }
}
