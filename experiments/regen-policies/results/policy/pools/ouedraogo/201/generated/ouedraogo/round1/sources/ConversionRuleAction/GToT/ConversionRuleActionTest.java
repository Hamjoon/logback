package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /** 
     * Small concrete subclass that exposes the protected methods of 
     * {@link ConversionRuleAction} for testing.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public ConversionRuleModel callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                                         String name,
                                                         AttributesImpl attrs) {
            Model model = super.buildCurrentModel(ctx, name, attrs);
            // The method is declared to return Model, but we know the concrete type.
            return (ConversionRuleModel) model;
        }
    }

    private TestableConversionRuleAction action;
    private SaxEventInterpretationContext seic;
    private Context context;

    @Before
    public void setUp() {
        context = new ContextBase();
        // SaxEventInterpreter is not needed for the logic we test, so we pass null.
        seic = new SaxEventInterpretationContext(context, null);
        action = new TestableConversionRuleAction();
    }

    /* ----------------------------------------------------------------------
     * validPreconditions() – basic happy‑path scenarios
     * ---------------------------------------------------------------------- */

    @Test
    public void validPreconditions_withOnlyClassAttribute_returnsTrue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        boolean result = action.callValidPreconditions(seic, "conversionRule", attrs);
        assertTrue("Preconditions should be satisfied when CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_withOnlyDeprecatedConverterClass_returnsTrue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.DeprecatedConverter");
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        boolean result = action.callValidPreconditions(seic, "conversionRule", attrs);
        assertTrue("Preconditions should be satisfied when only deprecated CONVERTER_CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_withBothClassAndConverterClass_returnsTrue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "my.package.NewConverter");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.OldConverter");
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        boolean result = action.callValidPreconditions(seic, "conversionRule", attrs);
        assertTrue("Preconditions should be satisfied when both attributes are present (class overrides)", result);
    }

    @Test
    public void validPreconditions_missingBothClassAndConverterClass_returnsFalse() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        boolean result = action.callValidPreconditions(seic, "conversionRule", attrs);
        assertFalse("Preconditions must fail when neither CLASS_ATTRIBUTE nor CONVERTER_CLASS_ATTRIBUTE is provided", result);
    }

    @Test
    public void validPreconditions_emptyClassAttribute_isTreatedAsMissing() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "   "); // spaces only
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        boolean result = action.callValidPreconditions(seic, "conversionRule", attrs);
        // spaces are considered empty by OptionHelper.isNullOrEmpty, therefore treated as missing.
        assertFalse("Empty (or whitespace) CLASS_ATTRIBUTE should be treated as missing", result);
    }

    /* ----------------------------------------------------------------------
     * buildCurrentModel() – attribute handling
     * ---------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_onlyConversionWordAndConverterClass_setsBothFields() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word1");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.ConverterA");

        ConversionRuleModel model = action.callBuildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("Conversion word must be copied", "word1", model.getConversionWord());
        assertEquals("Converter class must be set from deprecated attribute", "my.package.ConverterA", model.getConverterClass());
    }

    @Test
    public void buildCurrentModel_classAttributeOverridesConverterClass() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word2");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.ConverterOld");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "my.package.ConverterNew");

        ConversionRuleModel model = action.callBuildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("Conversion word must be copied", "word2", model.getConversionWord());
        assertEquals("CLASS_ATTRIBUTE should override CONVERTER_CLASS_ATTRIBUTE", "my.package.ConverterNew", model.getConverterClass());
    }

    @Test
    public void buildCurrentModel_onlyClassAttribute_setsClass() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word3");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "my.package.OnlyClass");

        ConversionRuleModel model = action.callBuildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("Conversion word must be copied", "word3", model.getConversionWord());
        assertEquals("Class attribute must be used when converterClass is absent", "my.package.OnlyClass", model.getConverterClass());
    }

    @Test
    public void buildCurrentModel_emptyClassAttribute_isIgnored() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word4");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only

        ConversionRuleModel model = action.callBuildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("Conversion word must be copied", "word4", model.getConversionWord());
        assertNull("Whitespace-only CLASS_ATTRIBUTE should be ignored, leaving converter class null", model.getConverterClass());
    }

    @Test
    public void buildCurrentModel_missingConversionWord_resultsInNullConversionWord() {
        AttributesImpl attrs = new AttributesImpl();
        // No conversionWord attribute at all
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "my.package.SomeConverter");

        ConversionRuleModel model = action.callBuildCurrentModel(seic, "conversionRule", attrs);

        assertNull("Conversion word should be null when attribute is missing", model.getConversionWord());
        assertEquals("Class attribute should still be set", "my.package.SomeConverter", model.getConverterClass());
    }
}
