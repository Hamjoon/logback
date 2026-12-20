package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The tests focus on the two protected methods that {@code AppenderRefAction}
 * overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks the presence/validity of the
 *   {@code ref} attribute.</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link AppenderRefModel}
 *   instance and copies the {@code ref} attribute value.</li>
 * </ul>
 *
 * Because the methods are protected we expose them through a tiny concrete
 * subclass that provides public wrappers.  No mocking frameworks are used;
 * real objects from the public API are instantiated.
 */
public class AppenderRefActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link AppenderRefAction}
     * publicly accessible for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * requires a {@link ch.qos.logback.core.Context} and a {@link SaxEventInterpreter}.
     * For the purpose of these unit tests the logging context is not used, so we
     * safely pass {@code null} for both arguments – the methods under test never
     * dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * ----------------------------------------------------------------------
     * Test cases for {@code validPreconditions}
     * ----------------------------------------------------------------------
     */

    @Test
    public void validPreconditions_WithRefAttribute_ReturnsTrue() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Build attributes containing the mandatory REF attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        boolean result = action.callValidPreconditions(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        // The pre‑condition validator should accept a present REF attribute.
        assertTrue("Preconditions should be valid when REF attribute is supplied", result);
    }

    @Test
    public void validPreconditions_WithoutRefAttribute_ReturnsFalse() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // No attributes at all – REF is missing.
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        // The validator is expected to reject a missing REF attribute.
        assertFalse("Preconditions should be invalid when REF attribute is missing", result);
    }

    @Test
    public void validPreconditions_WithEmptyRefValue_ReturnsTrue() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // REF attribute is present but its value is the empty string.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        boolean result = action.callValidPreconditions(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        // An empty value is still a value; the validator only checks presence.
        assertTrue("Preconditions should be valid when REF attribute is present even if empty", result);
    }

    /**
     * ----------------------------------------------------------------------
     * Test cases for {@code buildCurrentModel}
     * ----------------------------------------------------------------------
     */

    @Test
    public void buildCurrentModel_CreatesAppenderRefModel_WithRefSet() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Attributes with a concrete REF value.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "fileAppender");

        Model model = action.callBuildCurrentModel(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        // The returned model must be an instance of AppenderRefModel.
        assertTrue("Model should be an instance of AppenderRefModel",
                model instanceof AppenderRefModel);

        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("The ref property must be copied from the attribute",
                "fileAppender", arm.getRef());
    }

    @Test
    public void buildCurrentModel_WithMissingRefAttribute_SetsNullRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // No REF attribute – getValue will return null.
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;

        // The model should contain a null reference.
        assertNull("When REF attribute is missing, the model's ref should be null", arm.getRef());
    }

    @Test
    public void buildCurrentModel_WithEmptyRefValue_SetsEmptyStringRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // REF attribute present but empty.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        Model model = action.callBuildCurrentModel(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;

        // The ref should be the empty string (not null).
        assertEquals("When REF attribute is empty, the model's ref should be empty string",
                "", arm.getRef());
    }

    /**
     * ----------------------------------------------------------------------
     * Additional sanity check – ensure that the model returned by
     * {@code buildCurrentModel} is independent of the original Attributes
     * instance (i.e., changes to the Attributes after the call do not affect
     * the model).
     * ----------------------------------------------------------------------
     */
    @Test
    public void buildCurrentModel_IsImmutableWithRespectToAttributesAfterCall() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "initialRef");

        Model model = action.callBuildCurrentModel(
                createInterpretationContext(),
                "appender-ref",
                attrs);

        // Mutate the Attributes after the model has been built.
        attrs.setValue(0, "changedRef");

        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Model must retain the original REF value even after the Attributes are mutated",
                "initialRef", arm.getRef());
    }
}
