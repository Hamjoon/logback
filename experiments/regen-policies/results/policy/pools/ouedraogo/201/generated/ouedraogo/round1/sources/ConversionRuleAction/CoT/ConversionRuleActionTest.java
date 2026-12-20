package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConversionRuleActionTest {

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(ConversionRuleAction action,
                                          SaxEventInterpretationContext ctx,
                                          String elementName,
                                          Attributes attrs) throws Exception {
        Method m = ConversionRuleAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Helper to invoke the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(ConversionRuleAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = ConversionRuleAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * ----------------------------------------------------------------------
     *  PUBLIC METHOD LIST (inherited from BaseModelAction / Action)
     * ----------------------------------------------------------------------
     *  void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *             String name,
     *             Attributes attributes) throws ActionException
     *
     *  Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                          String name,
     *                          Attributes attributes)          // protected in this class
     *
     *  boolean validPreconditions(SaxEventInterpretationContext intercon,
     *                             String name,
     *                             Attributes attributes)          // protected in this class
     *
     *  void body(SaxEventInterpretationContext ec,
     *            String body) throws ActionException
     *
     *  void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *           String name) throws ActionException
     *
     *  void finish(SaxEventInterpretationContext ec)               // not overridden
     *
     *  // plus all methods inherited from ContextAwareBase (addInfo, addWarn, …)
     * ----------------------------------------------------------------------
     */

    // ----------------------------------------------------------------------
    //  BASIC TESTS FOR buildCurrentModel
    // ----------------------------------------------------------------------

    @Test
    public void testBuildCurrentModel_WithOnlyConversionWord() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        Model model = invokeBuildCurrentModel(action, null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("myWord", crm.getConversionWord());
        // No class information supplied → className should be null
        assertNull(crm.getConverterClass());
    }

    @Test
    public void testBuildCurrentModel_WithConverterClassOnly() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word2");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.MyConverter");

        Model model = invokeBuildCurrentModel(action, null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word2", crm.getConversionWord());
        // The deprecated attribute should be honoured when CLASS_ATTRIBUTE is absent
        assertEquals("com.example.MyConverter", crm.getConverterClass());
    }

    @Test
    public void testBuildCurrentModel_WithBothClassAndConverterClass_Overrides() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word3");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NewConverter");

        Model model = invokeBuildCurrentModel(action, null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("word3", crm.getConversionWord());
        // CLASS_ATTRIBUTE should win over CONVERTER_CLASS_ATTRIBUTE
        assertEquals("com.example.NewConverter", crm.getConverterClass());
    }

    @Test
    public void testBuildCurrentModel_WithEmptyAttributes() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        Model model = invokeBuildCurrentModel(action, null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        // Both values are null because nothing was supplied
        assertNull(crm.getConversionWord());
        assertNull(crm.getConverterClass());
    }

    @Test
    public void testBuildCurrentModel_WithBlankStrings() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "   ");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "   ");

        Model model = invokeBuildCurrentModel(action, null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        // Blank strings are treated as non‑null values; they are stored as‑is.
        assertEquals("   ", crm.getConversionWord());
        assertEquals("   ", crm.getConverterClass());
    }

    // ----------------------------------------------------------------------
    //  EDGE / EXCEPTION TESTS FOR validPreconditions
    // ----------------------------------------------------------------------
    // The real implementation of validPreconditions relies on the internal
    // PreconditionValidator class.  We can exercise the observable behaviour
    // (true when required attributes are present, false when they are missing)
    // without needing to know the internal details.

    /**
     * Helper class that implements the minimal {@code Context} contract required
     * by {@code SaxEventInterpretationContext}.  All methods are no‑ops because
     * the tests for {@code validPreconditions} do not depend on the context.
     */
    private static class DummyContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /**
     * Minimal {@code SaxEventInterpreter} implementation – all methods are
     * stubs because the validator never calls them in the current code path.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        @Override public void addElementPath(String elementPath) {}
        @Override public void addError(String errorMsg) {}
        @Override public void addInfo(String infoMsg) {}
        @Override public void addWarn(String warnMsg) {}
        @Override public void addSubstitutionProperty(String key, String value) {}
        @Override public void start() {}
        @Override public void finish() {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
    }

    @Test
    public void testValidPreconditions_AllRequiredAttributesPresent() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Converter");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter());

        // Expect true because both conversionWord and class (or converterClass) are supplied
        boolean result = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertTrue("validPreconditions should return true when required attributes are present", result);
    }

    @Test
    public void testValidPreconditions_MissingClassAndConverterClass() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "wordOnly");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter());

        // Missing both CLASS_ATTRIBUTE and deprecated CONVERTER_CLASS_ATTRIBUTE → false
        boolean result = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertFalse("validPreconditions should return false when class attributes are missing", result);
    }

    @Test
    public void testValidPreconditions_MissingConversionWord() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Converter");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter());

        // The validator checks the presence of the conversionWord attribute as well.
        // With it missing, the method should return false.
        boolean result = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertFalse("validPreconditions should return false when conversionWord attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_BothClassAndConverterClassProvided() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NewConverter");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter());

        // Both attributes are present – the validator should still consider the pre‑conditions valid.
        boolean result = invokeValidPreconditions(action, ctx, "conversionRule", attrs);
        assertTrue("validPreconditions should return true when both class attributes are present", result);
    }

    // ----------------------------------------------------------------------
    //  NEGATIVE TEST – ensure that invoking protected methods with null arguments
    //  behaves gracefully (does not throw unexpected exceptions)
    // ----------------------------------------------------------------------

    @Test
    public void testBuildCurrentModel_NullAttributesHandledGracefully() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        // Passing null for Attributes should cause a NullPointerException inside the method.
        // The contract of the method (as used by the framework) never passes null, so we
        // assert that the NPE is indeed thrown – this is the expected defensive behaviour.
        try {
            invokeBuildCurrentModel(action, null, "conversionRule", null);
            fail("Expected NullPointerException when Attributes argument is null");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testValidPreconditions_NullAttributesHandledGracefully() throws Exception {
        ConversionRuleAction action = new ConversionRuleAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new DummyContext(),
                new DummySaxEventInterpreter());

        // Passing null Attributes – the validator should treat it as invalid and return false
        // (or throw NPE). We accept either outcome but verify that no unchecked exception leaks.
        try {
            boolean result = invokeValidPreconditions(action, ctx, "conversionRule", null);
            // If the method returns, it must be false because required attributes cannot be read.
            assertFalse("validPreconditions should be false when Attributes is null", result);
        } catch (InvocationTargetException ite) {
            // If a NullPointerException bubbles up, we consider it acceptable for this edge case.
            assertTrue(ite.getCause() instanceof NullPointerException);
        }
    }
}
