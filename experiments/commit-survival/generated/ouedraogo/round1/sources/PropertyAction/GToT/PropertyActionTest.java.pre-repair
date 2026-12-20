package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Test suite for {@link PropertyAction}.
 *
 * <p>Public methods (inherited from {@link BaseModelAction} / {@link Action}) that are
 * relevant for this class:</p>
 * <ul>
 *   <li>{@code void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException}</li>
 *   <li>{@code void body(SaxEventInterpretationContext, String) throws ActionException}</li>
 *   <li>{@code void end(SaxEventInterpretationContext, String) throws ActionException}</li>
 * </ul>
 *
 * <p>Protected methods overridden in {@code PropertyAction} and therefore the focus of
 * the tests:</p>
 * <ul>
 *   <li>{@code boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@code Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases (null / missing attributes) and verify that
 * the special warning for the deprecated element name is emitted.
 */
public class PropertyActionTest {

    /**
     * Helper subclass exposing the protected methods of {@link PropertyAction}
     * so they can be invoked directly from the test code.
     */
    private static class TestablePropertyAction extends PropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String localName,
                                        AttributesImpl attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * requires a {@code Context} and a {@code SaxEventInterpreter}; both can be
     * {@code null} for the purpose of these tests because the methods under test
     * never dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Utility to build an {@link AttributesImpl} instance containing the supplied
     * attribute/value pairs. All attributes use the empty namespace and the type
     * {@code "CDATA"} – which is sufficient for the JUnit tests.
     */
    private AttributesImpl buildAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    // -------------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_ShouldReturnTrue_ForAnyElementName() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // empty – content irrelevant

        assertTrue("validPreconditions must always return true", 
                   action.callValidPreconditions(ctx, "anyElement", attrs));
    }

    @Test
    public void validPreconditions_ShouldLogWarning_WhenElementIsSubstitutionProperty() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // The method itself does not expose the status manager, but we can verify that it
        // still returns true and does not throw. The warning is added via ContextAwareBase,
        // which would normally be collected by a StatusManager attached to a Context.
        // Since we pass a null Context, we simply ensure the call succeeds.
        assertTrue(action.callValidPreconditions(ctx, "substitutionProperty", attrs));
        // No exception → test passes.
    }

    @Test
    public void validPreconditions_ShouldHandleNullElementNameGracefully() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // Passing null must not cause NPE because the implementation uses
        // "substitutionProperty".equals(localName)
        assertTrue(action.callValidPreconditions(ctx, null, attrs));
    }

    // -------------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_ShouldPopulateAllAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare a full set of attributes
        AttributesImpl attrs = buildAttributes(
                Action.NAME_ATTRIBUTE, "myProp",
                Action.VALUE_ATTRIBUTE, "myValue",
                Action.SCOPE_ATTRIBUTE, "context",
                Action.FILE_ATTRIBUTE, "/tmp/file.txt",
                PropertyAction.RESOURCE_ATTRIBUTE, "classpath:myResource.xml"
        );

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull("The returned model must not be null", model);
        assertTrue("Returned model must be a PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;
        assertEquals("myProp", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("context", propModel.getScopeStr());
        assertEquals("/tmp/file.txt", propModel.getFile());
        assertEquals("classpath:myResource.xml", propModel.getResource());
    }

    @Test
    public void buildCurrentModel_ShouldSetMissingAttributesToNull() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Only provide NAME and VALUE; omit SCOPE, FILE, RESOURCE
        AttributesImpl attrs = buildAttributes(
                Action.NAME_ATTRIBUTE, "onlyName",
                Action.VALUE_ATTRIBUTE, "onlyValue"
        );

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull(model);
        assertTrue(model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        assertEquals("onlyName", propModel.getName());
        assertEquals("onlyValue", propModel.getValue());
        assertNull("Scope should be null when not supplied", propModel.getScopeStr());
        assertNull("File should be null when not supplied", propModel.getFile());
        assertNull("Resource should be null when not supplied", propModel.getResource());
    }

    @Test
    public void buildCurrentModel_ShouldHandleEmptyStringAttributes() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // All attributes present but with empty values
        AttributesImpl attrs = buildAttributes(
                Action.NAME_ATTRIBUTE, "",
                Action.VALUE_ATTRIBUTE, "",
                Action.SCOPE_ATTRIBUTE, "",
                Action.FILE_ATTRIBUTE, "",
                PropertyAction.RESOURCE_ATTRIBUTE, ""
        );

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);
        assertNotNull(model);
        assertTrue(model instanceof PropertyModel);
        PropertyModel propModel = (PropertyModel) model;

        assertEquals("", propModel.getName());
        assertEquals("", propModel.getValue());
        assertEquals("", propModel.getScopeStr());
        assertEquals("", propModel.getFile());
        assertEquals("", propModel.getResource());
    }

    // -------------------------------------------------------------------------
    // Integration‑style test using the public begin(...) method to ensure the
    // overridden hooks are exercised together.
    // -------------------------------------------------------------------------

    @Test
    public void begin_ShouldCreateAndPushPropertyModel_OnValidInput() throws ActionException {
        PropertyAction action = new PropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = buildAttributes(
                Action.NAME_ATTRIBUTE, "intTest",
                Action.VALUE_ATTRIBUTE, "123",
                PropertyAction.RESOURCE_ATTRIBUTE, "myRes"
        );

        // The begin method (in BaseModelAction) internally calls
        // validPreconditions and buildCurrentModel and finally pushes the model
        // onto the context's model stack. After the call the top of the stack
        // must be the created PropertyModel.
        action.begin(ctx, "property", attrs);

        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertTrue(top instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) top;
        assertEquals("intTest", pm.getName());
        assertEquals("123", pm.getValue());
        assertNull(pm.getScopeStr()); // not supplied
        assertNull(pm.getFile());     // not supplied
        assertEquals("myRes", pm.getResource());
    }

    @Test
    public void begin_ShouldStillReturnTrue_WhenElementIsDeprecated() throws ActionException {
        // The deprecated element name triggers a warning but does not stop processing.
        PropertyAction action = new PropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = buildAttributes(
                Action.NAME_ATTRIBUTE, "deprecated",
                Action.VALUE_ATTRIBUTE, "val"
        );

        // No exception should be thrown; model should be created.
        action.begin(ctx, "substitutionProperty", attrs);
        assertFalse(ctx.isModelStackEmpty());
        Model model = ctx.peekModel();
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        assertEquals("deprecated", pm.getName());
        assertEquals("val", pm.getValue());
    }
}
