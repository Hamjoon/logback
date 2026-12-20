package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /**
     * Helper to invoke the protected {@code validPreconditions} method.
     */
    private boolean invokeValidPreconditions(ConversionRuleAction action,
                                              SaxEventInterpretationContext ctx,
                                              String name,
                                              Attributes attrs) throws Exception {
        Method m = ConversionRuleAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method.
     */
    private Model invokeBuildCurrentModel(ConversionRuleAction action,
                                          SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) throws Exception {
        Method m = ConversionRuleAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Creates a bare‑bones {@link SaxEventInterpretationContext}. The constructor
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * – the implementation used by {@code ConversionRuleAction} does not touch
     * the context during the two protected methods we test.
     */
    private SaxEventInterpretationContext createSeic() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /* --------------------------------------------------------------
     * Tests for validPreconditions()
     * -------------------------------------------------------------- */

    @Test
    public void validPreconditions_missingBothClassAttributes_returnsFalse() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        // No CLASS_ATTRIBUTE and no CONVERTER_CLASS_ATTRIBUTE

        boolean ok = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertFalse("Preconditions should be invalid when both class attributes are missing", ok);
    }

    @Test
    public void validPreconditions_onlyClassAttribute_present_returnsTrue() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "cWord");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyConverter");

        boolean ok = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertTrue("Preconditions should be valid when CLASS_ATTRIBUTE is present", ok);
    }

    @Test
    public void validPreconditions_onlyConverterClassAttribute_present_returnsTrue() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "cWord");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.LegacyConverter");

        boolean ok = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertTrue("Preconditions should be valid when deprecated CONVERTER_CLASS_ATTRIBUTE is present", ok);
    }

    @Test
    public void validPreconditions_bothClassAttributes_present_returnsTrue() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "cWord");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.LegacyConverter");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NewConverter");

        boolean ok = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertTrue("Preconditions should be valid when both class attributes are present", ok);
    }

    /* --------------------------------------------------------------
     * Tests for buildCurrentModel()
     * -------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_onlyConverterClass_setsClassName() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word1");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.Legacy");

        Model model = invokeBuildCurrentModel(action, ctx, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word1", crm.getConversionWord());
        assertEquals("com.example.Legacy", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_bothAttributes_classOverridesConverterClass() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word2");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.Legacy");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.New");

        Model model = invokeBuildCurrentModel(action, ctx, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word2", crm.getConversionWord());
        assertEquals("com.example.New", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_onlyClassAttribute_setsClassName() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word3");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.OnlyClass");

        Model model = invokeBuildCurrentModel(action, ctx, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word3", crm.getConversionWord());
        assertEquals("com.example.OnlyClass", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_emptyConverterClass_isIgnored() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word4");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "   "); // whitespace only

        Model model = invokeBuildCurrentModel(action, ctx, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word4", crm.getConversionWord());
        assertNull("Whitespace-only converterClass should be ignored", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_missingConversionWord_resultsInNullWord() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();
        SaxEventInterpretationContext ctx = createSeic();

        AttributesImpl attrs = new AttributesImpl();
        // No conversionWord attribute, only class attribute
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.SomeConverter");

        Model model = invokeBuildCurrentModel(action, ctx, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertNull("Conversion word should be null when attribute is missing", crm.getConversionWord());
        assertEquals("com.example.SomeConverter", crm.getConverterClass());
    }
}
