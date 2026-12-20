package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    private ConversionRuleAction action;
    private ContextBase context;
    private SaxEventInterpreter dummyInterpreter;

    @Before
    public void setUp() {
        // a minimal context implementation supplied by Logback
        context = new ContextBase();

        // a dummy interpreter – the tests do not need any real behaviour
        dummyInterpreter = org.mockito.Mockito.mock(SaxEventInterpreter.class);

        action = new ConversionRuleAction();
        action.setContext(context);
    }

    /**
     * Helper that creates a SaxEventInterpretationContext for the supplied attributes.
     */
    private SaxEventInterpretationContext createSeic(AttributesImpl attrs) {
        return new SaxEventInterpretationContext(context, dummyInterpreter);
    }

    /* -------------------------------------------------------------
     *  Tests for validPreconditions(...)
     * ------------------------------------------------------------- */

    @Test
    public void testValidPreconditionsBothAttributesPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "com.example.MyConverter");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.Deprecated");

        SaxEventInterpretationContext seic = createSeic(attrs);
        boolean result = action.validPreconditions(seic, "conversionRule", attrs);
        assertTrue("Both class attributes present should be valid (class overrides)", result);
    }

    @Test
    public void testValidPreconditionsOnlyClassAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "com.example.MyConverter");

        SaxEventInterpretationContext seic = createSeic(attrs);
        boolean result = action.validPreconditions(seic, "conversionRule", attrs);
        assertTrue("Only CLASS attribute present should be valid", result);
    }

    @Test
    public void testValidPreconditionsOnlyDeprecatedAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.Deprecated");

        SaxEventInterpretationContext seic = createSeic(attrs);
        boolean result = action.validPreconditions(seic, "conversionRule", attrs);
        assertTrue("Only deprecated converterClass attribute should be valid (with a warning)", result);
    }

    @Test
    public void testValidPreconditionsMissingBothClassAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        // No CLASS_ATTRIBUTE and no CONVERTER_CLASS_ATTRIBUTE

        SaxEventInterpretationContext seic = createSeic(attrs);
        boolean result = action.validPreconditions(seic, "conversionRule", attrs);
        assertFalse("Missing both class attributes should be invalid", result);
    }

    @Test
    public void testValidPreconditionsEmptyClassAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "   "); // only spaces

        SaxEventInterpretationContext seic = createSeic(attrs);
        boolean result = action.validPreconditions(seic, "conversionRule", attrs);
        // OptionHelper.isNullOrEmptyOrAllSpaces treats spaces as empty, therefore should be invalid
        assertFalse("Class attribute containing only spaces should be treated as missing", result);
    }

    /* -------------------------------------------------------------
     *  Tests for buildCurrentModel(...)
     * ------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModelUsesClassAttributeWhenBothPresent() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", "com.example.Primary");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.Deprecated");

        SaxEventInterpretationContext seic = createSeic(attrs);
        ConversionRuleModel model = (ConversionRuleModel) action.buildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("myWord", model.getConversionWord());
        // CLASS_ATTRIBUTE should override the deprecated one
        assertEquals("com.example.Primary", model.getConverterClass());
    }

    @Test
    public void testBuildCurrentModelUsesDeprecatedAttributeWhenClassMissing() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "anotherWord");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.DeprecatedOnly");

        SaxEventInterpretationContext seic = createSeic(attrs);
        ConversionRuleModel model = (ConversionRuleModel) action.buildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("anotherWord", model.getConversionWord());
        assertEquals("com.example.DeprecatedOnly", model.getConverterClass());
    }

    @Test
    public void testBuildCurrentModelNoClassAttributesResultsInNullClassName() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "noClassWord");

        SaxEventInterpretationContext seic = createSeic(attrs);
        ConversionRuleModel model = (ConversionRuleModel) action.buildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("noClassWord", model.getConversionWord());
        // When neither attribute is supplied the class name should stay null
        assertNull("Converter class should be null when no class attributes are present", model.getConverterClass());
    }

    @Test
    public void testBuildCurrentModelIgnoresEmptyClassAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "emptyClassWord");
        attrs.addAttribute("", "", JoranConstants.CLASS_ATTRIBUTE, "CDATA", ""); // empty string

        SaxEventInterpretationContext seic = createSeic(attrs);
        ConversionRuleModel model = (ConversionRuleModel) action.buildCurrentModel(seic, "conversionRule", attrs);

        assertEquals("emptyClassWord", model.getConversionWord());
        // Empty class attribute is treated as not present => null
        assertNull("Converter class should be null when class attribute is empty", model.getConverterClass());
    }
}
