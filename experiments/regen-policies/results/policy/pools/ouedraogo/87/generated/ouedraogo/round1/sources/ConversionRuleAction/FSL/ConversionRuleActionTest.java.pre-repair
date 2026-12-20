package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConversionRuleAction}.
 *
 * The tests focus on the two overridden protected methods:
 *
 * <ul>
 *   <li>{@code buildCurrentModel}</li>
 *   <li>{@code validPreconditions}</li>
 * </ul>
 *
 * Because the methods are protected we expose them via a small
 * concrete subclass that simply delegates to the super‑class
 * implementation.  No mocking frameworks are used – all objects are
 * instantiated directly with the public constructors that are part of
 * the supplied API.
 */
public class ConversionRuleActionTest {

    /**
     * Helper subclass that makes the protected methods of
     * {@link ConversionRuleAction} publicly accessible for testing.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        Model buildModel(SaxEventInterpretationContext ctx, Attributes attrs) {
            // name of the element is irrelevant for the current logic
            return super.buildCurrentModel(ctx, "conversionRule", attrs);
        }

        boolean checkPreconditions(SaxEventInterpretationContext ctx, Attributes attrs) {
            return super.validPreconditions(ctx, "conversionRule", attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The
     * constructor of {@code SaxEventInterpretationContext} requires a
     * {@link ch.qos.logback.core.Context} and a {@link SaxEventInterpreter}.
     * For the purpose of these tests a {@code null} value is sufficient
     * because the methods under test never touch the context.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /**
     * Utility method to create an {@link Attributes} instance containing
     * the supplied attribute name/value pairs.
     */
    private Attributes attrs(String... nameValuePairs) {
        AttributesImpl a = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            a.addAttribute("", "", name, "CDATA", value);
        }
        return a;
    }

    // -----------------------------------------------------------------
    // Tests for buildCurrentModel
    // -----------------------------------------------------------------

    @Test
    public void buildModel_setsConversionWord() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord",
                Action.CLASS_ATTRIBUTE, "my.package.MyConverter"
        );

        Model m = action.buildModel(ctx, atts);
        assertTrue(m instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        assertEquals("myWord", crm.getConversionWord());
    }

    @Test
    public void buildModel_usesConverterClassWhenClassMissing() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "cw",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Conv"
        );

        Model m = action.buildModel(ctx, atts);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        // The implementation calls setClassName which maps to the
        // logical "converter class".  getConverterClass should reflect it.
        assertEquals("com.example.Conv", crm.getConverterClass());
    }

    @Test
    public void buildModel_classOverridesConverterClass() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "override",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConv",
                Action.CLASS_ATTRIBUTE, "com.example.NewConv"
        );

        Model m = action.buildModel(ctx, atts);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        // The "class" attribute must win over the deprecated
        // "converterClass" attribute.
        assertEquals("com.example.NewConv", crm.getConverterClass());
    }

    @Test
    public void buildModel_classOnly() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "onlyClass",
                Action.CLASS_ATTRIBUTE, "com.example.OnlyClass"
        );

        Model m = action.buildModel(ctx, atts);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        assertEquals("com.example.OnlyClass", crm.getConverterClass());
    }

    @Test
    public void buildModel_missingBothClassAttributesResultsInNullConverter() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "noClass"
                // neither CLASS_ATTRIBUTE nor CONVERTER_CLASS_ATTRIBUTE
        );

        Model m = action.buildModel(ctx, atts);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        assertNull(crm.getConverterClass());
    }

    @Test
    public void buildModel_emptyConversionWordIsPreservedAsEmptyString() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                JoranConstants.CONVERSION_WORD_ATTRIBUTE, "",
                Action.CLASS_ATTRIBUTE, "com.example.EmptyWord"
        );

        Model m = action.buildModel(ctx, atts);
        ConversionRuleModel crm = (ConversionRuleModel) m;

        assertEquals("", crm.getConversionWord());
    }

    // -----------------------------------------------------------------
    // Tests for validPreconditions
    // -----------------------------------------------------------------

    @Test
    public void validPreconditions_acceptsWhenClassAttributePresent() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Only the mandatory 'class' attribute is supplied.
        Attributes atts = attrs(
                Action.CLASS_ATTRIBUTE, "com.example.Valid"
        );

        assertTrue(action.checkPreconditions(ctx, atts));
    }

    @Test
    public void validPreconditions_acceptsWhenConverterClassAttributePresent() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Only the deprecated attribute is supplied – still valid.
        Attributes atts = attrs(
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Deprecated"
        );

        assertTrue(action.checkPreconditions(ctx, atts));
    }

    @Test
    public void validPreconditions_rejectsWhenBothClassAttributesMissing() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No class‑related attribute at all.
        Attributes atts = attrs(); // empty attribute list

        assertFalse(action.checkPreconditions(ctx, atts));
    }

    @Test
    public void validPreconditions_warnsWhenBothAttributesPresent() {
        // The PreconditionValidator used inside the method writes warnings
        // to the action's status manager.  We cannot capture the warnings
        // without a concrete Context/StatusManager implementation, but we can
        // verify that the method still returns true (i.e. the pre‑conditions
        // are considered valid) when both attributes are supplied.
        TestableConversionRuleAction action = new TestableConversionRuleAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes atts = attrs(
                Action.CLASS_ATTRIBUTE, "com.example.New",
                ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Old"
        );

        assertTrue(action.checkPreconditions(ctx, atts));
    }
}
