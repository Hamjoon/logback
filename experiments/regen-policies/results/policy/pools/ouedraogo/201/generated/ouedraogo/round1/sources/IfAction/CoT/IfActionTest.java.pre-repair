package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * Helper to invoke the protected {@code validPreconditions} method.
     */
    private boolean invokeValidPreconditions(IfAction action,
                                              SaxEventInterpretationContext ctx,
                                              String name,
                                              AttributesImpl attrs) throws Exception {
        Method m = IfAction.class.getDeclaredMethod("validPreconditions",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method.
     */
    private Model invokeBuildCurrentModel(IfAction action,
                                          SaxEventInterpretationContext ctx,
                                          String name,
                                          AttributesImpl attrs) throws Exception {
        Method m = IfAction.class.getDeclaredMethod("buildCurrentModel",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor of the
     * real class only needs a {@code Context} and a {@code SaxEventInterpreter};
     * both can safely be {@code null} for the purpose of these unit tests because
     * the code under test does not touch them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /** --------------------------------------------------------------------
     *  Tests for validPreconditions()
     *  -----------------------------------------------------------------*/

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributePresent() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "true");

        boolean result = invokeValidPreconditions(action, ctx, "if", attrs);
        assertTrue("Preconditions should be valid when 'condition' attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeMissing() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No attributes added – condition attribute is missing
        AttributesImpl attrs = new AttributesImpl();

        boolean result = invokeValidPreconditions(action, ctx, "if", attrs);
        assertFalse("Preconditions should be invalid when 'condition' attribute is missing", result);
    }

    @Test
    public void validPreconditions_acceptsEmptyConditionValue() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "");

        // An empty string is still a value; the validator should treat the attribute as present.
        boolean result = invokeValidPreconditions(action, ctx, "if", attrs);
        assertTrue("Preconditions should be valid when 'condition' attribute is present even if empty", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null for the Attributes argument – the implementation calls
        // attributes.getValue(..) which will throw NPE.
        invokeValidPreconditions(action, ctx, "if", null);
    }

    /** --------------------------------------------------------------------
     *  Tests for buildCurrentModel()
     *  -----------------------------------------------------------------*/

    @Test
    public void buildCurrentModel_createsIfModelWithCondition() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");

        Model model = invokeBuildCurrentModel(action, ctx, "if", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be set correctly", "someCondition", ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_returnsIfModelEvenWhenConditionMissing() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No condition attribute
        AttributesImpl attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "if", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_handlesEmptyConditionValue() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "");

        Model model = invokeBuildCurrentModel(action, ctx, "if", attrs);
        assertTrue("Model should be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be empty string when attribute value is empty", "", ifModel.getCondition());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPEWhenAttributesIsNull() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Null attributes will cause NPE when getValue is called.
        invokeBuildCurrentModel(action, ctx, "if", null);
    }

    /** --------------------------------------------------------------------
     *  Additional sanity checks
     *  -----------------------------------------------------------------*/

    @Test
    public void buildCurrentModel_returnsNewInstanceEachCall() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond1");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond2");

        Model model1 = invokeBuildCurrentModel(action, ctx, "if", attrs1);
        Model model2 = invokeBuildCurrentModel(action, ctx, "if", attrs2);

        assertNotSame("Each call should produce a distinct model instance", model1, model2);
        assertEquals("First model should keep its condition", "cond1", ((IfModel) model1).getCondition());
        assertEquals("Second model should keep its condition", "cond2", ((IfModel) model2).getCondition());
    }
}
