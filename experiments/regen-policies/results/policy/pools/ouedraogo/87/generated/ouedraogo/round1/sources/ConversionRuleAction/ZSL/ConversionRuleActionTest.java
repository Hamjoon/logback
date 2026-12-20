package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.ContextBase;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConversionRuleActionTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required to create a SaxEventInterpretationContext.
     *  --------------------------------------------------------------------
     */
    private static class TestContext implements Context {
        private StatusManager statusManager = new TestStatusManager();

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setMaxCallerDataCount(int maxCallerDataCount) {}
        @Override public int getMaxCallerDataCount() { return 0; }
        @Override public void setContextBase(ContextBase contextBase) {}
        @Override public ContextBase getContextBase() { return null; }
        @Override public StatusManager getStatusManager() { return statusManager; }
    }

    private static class TestStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable t) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public void add(Status status) {}
        @Override public void addAll(StatusManager other) {}
        @Override public void addAll(StatusManager other, int level) {}
        @Override public void add(Status status, int i) {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public int getCount() { return 0; }
        @Override public void clear() {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public boolean contains(Status status) { return false; }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a fresh Action with the required context.
     *  --------------------------------------------------------------------
     */
    private ConversionRuleAction createAction() {
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(new TestContext());
        return action;
    }

    /** --------------------------------------------------------------------
     *  Test that buildCurrentModel correctly copies the conversionWord attribute.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelSetsConversionWord() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");

        Model model = action.buildCurrentModel(null, "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("myWord", crm.getConversionWord());
    }

    /** --------------------------------------------------------------------
     *  When only the deprecated converterClass attribute is supplied, the model
     *  should contain that class name.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelOnlyConverterClass() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");

        Model model = action.buildCurrentModel(null, "conversionRule", attrs);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("com.example.OldConverter", crm.getConverterClass());
    }

    /** --------------------------------------------------------------------
     *  When both converterClass (deprecated) and class attributes are supplied,
     *  the newer class attribute must win.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelClassOverridesConverterClass() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NewConverter");

        Model model = action.buildCurrentModel(null, "conversionRule", attrs);
        ConversionRuleModel crm = (ConversionRuleModel) model;

        assertEquals("com.example.NewConverter", crm.getConverterClass());
    }

    /** --------------------------------------------------------------------
     *  validPreconditions should reject a configuration that lacks both
     *  class and converterClass attributes.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditionsFailsWhenClassMissing() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");

        boolean result = action.validPreconditions(new SaxEventInterpretationContext(new TestContext(), null),
                "conversionRule", attrs);
        assertFalse("Preconditions must be false when class attributes are missing", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions should succeed when the deprecated attribute is present.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditionsSucceedsWithDeprecatedAttribute() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");

        boolean result = action.validPreconditions(new SaxEventInterpretationContext(new TestContext(), null),
                "conversionRule", attrs);
        assertTrue("Preconditions should be true when deprecated attribute is supplied", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions should succeed when both class and deprecated attributes
     *  are present (the newer one overrides).  The method must still return true.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditionsSucceedsWithBothAttributes() {
        ConversionRuleAction action = createAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "word");
        attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "com.example.OldConverter");
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NewConverter");

        boolean result = action.validPreconditions(new SaxEventInterpretationContext(new TestContext(), null),
                "conversionRule", attrs);
        assertTrue("Preconditions should be true when both attributes are supplied", result);
    }
}
