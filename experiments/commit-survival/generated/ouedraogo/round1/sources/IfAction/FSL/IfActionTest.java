package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class IfActionTest {

    /**
     * Helper that creates a fresh {@link SaxEventInterpretationContext}
     * using {@code null} for the {@link ch.qos.logback.core.Context}
     * and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * because the tests exercise only the logic inside {@link IfAction}
     * that does not depend on those collaborators.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Calls the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(IfAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = IfAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /**
     * Calls the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(IfAction action,
                                           SaxEventInterpretationContext ctx,
                                           String elementName,
                                           Attributes attrs) throws Exception {
        Method m = IfAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, elementName, attrs);
    }

    @Test
    public void constantConditionAttribute_isCorrect() {
        assertEquals("condition", IfAction.CONDITION_ATTRIBUTE);
    }

    @Test
    public void validPreconditions_returnsTrueWhenConditionIsPresent() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "true");

        boolean result = invokeValidPreconditions(action, ctx, "if", attrs);
        assertTrue("Preconditions should be valid when the 'condition' attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionIsMissing() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No attributes at all
        AttributesImpl attrs = new AttributesImpl();

        boolean result = invokeValidPreconditions(action, ctx, "if", attrs);
        assertFalse("Preconditions should be invalid when the 'condition' attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_createsIfModelWithCondition() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String expectedCondition = "${some.property} == true";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", expectedCondition);

        Model model = invokeBuildCurrentModel(action, ctx, "if", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition set on IfModel must match the attribute value",
                expectedCondition, ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_createsIfModelWithNullConditionWhenMissing() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No 'condition' attribute
        AttributesImpl attrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "if", attrs);
        assertNotNull("Model must not be null even when condition attribute is missing", model);
        assertTrue("Model must be an instance of IfModel", model instanceof IfModel);

        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when the attribute is absent", ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() throws Exception {
        IfAction action = new IfAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond1");

        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "cond2");

        Model model1 = invokeBuildCurrentModel(action, ctx, "if", attrs1);
        Model model2 = invokeBuildCurrentModel(action, ctx, "if", attrs2);

        assertNotSame("Each invocation must produce a new IfModel instance", model1, model2);
        assertEquals("First model must contain its own condition", "cond1", ((IfModel) model1).getCondition());
        assertEquals("Second model must contain its own condition", "cond2", ((IfModel) model2).getCondition());
    }
}
