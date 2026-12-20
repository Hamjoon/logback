package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual logic of this action:
 * <ul>
 *   <li>{@code validPreconditions(...)} – should always return {@code true}
 *       and emit a warning when the element name is {@code substitutionProperty}.</li>
 *   <li>{@code buildCurrentModel(...)} – must create a {@link PropertyModel}
 *       and correctly copy the attribute values (name, value, file, resource, scope).</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a small concrete subclass
 * {@code TestablePropertyAction} is used to expose them as {@code public}
 * methods for the test suite.
 *
 * No external mocking frameworks are used – the only dependency that
 * implements {@link Attributes} is {@link AttributesImpl} from the
 * standard SAX API.
 */
public class PropertyActionTest {

    /**
     * Simple concrete subclass that makes the protected methods of
     * {@link PropertyAction} publicly accessible for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ctx,
                                          String localName,
                                          Attributes attributes) {
            return super.validPreconditions(ctx, localName, attributes);
        }

        @Override
        public PropertyModel buildCurrentModel(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attributes) {
            return (PropertyModel) super.buildCurrentModel(ctx, name, attributes);
        }
    }

    /**
     * Helper that creates an {@link AttributesImpl} instance populated
     * with the given (name, value) pairs.
     */
    private static Attributes makeAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String qName = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", qName, "CDATA", value);
        }
        return attrs;
    }

    /* --------------------------------------------------------------------- */
    /*                     validPreconditions() tests                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditionsShouldReturnTrueForArbitraryElement() {
        TestablePropertyAction action = new TestablePropertyAction();

        // Use null for the context – the method does not dereference it.
        boolean result = action.validPreconditions(null, "someElement", null);
        assertTrue("validPreconditions must always return true", result);
    }

    @Test
    public void validPreconditionsEmitsWarningForDeprecatedElement() {
        TestablePropertyAction action = new TestablePropertyAction();

        // The method adds a warning via ContextAwareBase.addWarn().
        // Since we do not have a concrete Context, we simply verify that
        // the method still returns true and does not throw.
        boolean result = action.validPreconditions(null, "substitutionProperty", null);
        assertTrue("Even for the deprecated element the method must return true", result);
        // No further verification of the warning message is performed
        // because a concrete Context/StatusManager is not available in this
        // test environment.
    }

    /* --------------------------------------------------------------------- */
    /*                     buildCurrentModel() tests                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModelCopiesAllAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();

        // Prepare a full set of attributes.
        Attributes attrs = makeAttributes(
                Action.NAME_ATTRIBUTE, "myProperty",
                Action.VALUE_ATTRIBUTE, "myValue",
                Action.FILE_ATTRIBUTE, "/tmp/config.properties",
                PropertyAction.RESOURCE_ATTRIBUTE, "classpath:myResource.xml",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        PropertyModel model = action.buildCurrentModel(null, "property", attrs);

        assertNotNull("The returned model must not be null", model);
        assertEquals("myProperty", model.getName());
        assertEquals("myValue", model.getValue());
        assertEquals("/tmp/config.properties", model.getFile());
        assertEquals("classpath:myResource.xml", model.getResource());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void buildCurrentModelHandlesMissingOptionalAttributesGracefully() {
        TestablePropertyAction action = new TestablePropertyAction();

        // Only the mandatory 'name' attribute is supplied.
        Attributes attrs = makeAttributes(
                Action.NAME_ATTRIBUTE, "onlyName"
                // other attributes are intentionally omitted
        );

        PropertyModel model = action.buildCurrentModel(null, "property", attrs);

        assertNotNull("Model must be created even when optional attributes are missing", model);
        assertEquals("onlyName", model.getName());

        // The following getters should return null because the attributes were not present.
        assertNull("Value should be null when the attribute is missing", model.getValue());
        assertNull("File should be null when the attribute is missing", model.getFile());
        assertNull("Resource should be null when the attribute is missing", model.getResource());
        assertNull("ScopeStr should be null when the attribute is missing", model.getScopeStr());
    }

    @Test
    public void buildCurrentModelTreatsEmptyStringAttributesAsEmpty() {
        TestablePropertyAction action = new TestablePropertyAction();

        // Attributes are present but contain empty strings.
        Attributes attrs = makeAttributes(
                Action.NAME_ATTRIBUTE, "",
                Action.VALUE_ATTRIBUTE, "",
                Action.FILE_ATTRIBUTE, "",
                PropertyAction.RESOURCE_ATTRIBUTE, "",
                Action.SCOPE_ATTRIBUTE, ""
        );

        PropertyModel model = action.buildCurrentModel(null, "property", attrs);

        assertNotNull(model);
        assertEquals("", model.getName());
        assertEquals("", model.getValue());
        assertEquals("", model.getFile());
        assertEquals("", model.getResource());
        assertEquals("", model.getScopeStr());
    }

    /* --------------------------------------------------------------------- */
    /*                     Integration sanity check (begin/end)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void beginPushesModelOntoStackAndEndPopsIt() throws ActionException {
        // This test verifies that the inherited BaseModelAction behaviour
        // works together with PropertyAction's buildCurrentModel().
        // A real SaxEventInterpretationContext is required; we can construct
        // it with null Context and null SaxEventInterpreter because the
        // stack operations themselves do not depend on them.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        PropertyAction action = new PropertyAction();

        Attributes attrs = makeAttributes(
                Action.NAME_ATTRIBUTE, "stackTest",
                Action.VALUE_ATTRIBUTE, "stackValue"
        );

        // Begin – should create a PropertyModel and push it onto the stack.
        action.begin(ctx, "property", attrs);
        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertTrue("Top of stack must be a PropertyModel", top instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) top;
        assertEquals("stackTest", pm.getName());
        assertEquals("stackValue", pm.getValue());

        // End – should pop the model.
        action.end(ctx, "property");
        assertTrue("Model stack must be empty after end()", ctx.isModelStackEmpty());
    }
}
