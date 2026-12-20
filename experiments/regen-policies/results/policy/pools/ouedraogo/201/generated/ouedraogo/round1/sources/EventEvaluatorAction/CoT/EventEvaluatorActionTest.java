package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class EventEvaluatorActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * instance.  The constructor of {@code SaxEventInterpretationContext}
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter},
     * which is sufficient for the tests that only exercise {@code validPreconditions}
     * and {@code buildCurrentModel}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * ----------------------------------------------------------------------
     * Tests for {@link EventEvaluatorAction#buildCurrentModel}
     * ----------------------------------------------------------------------
     */

    @Test
    public void buildCurrentModelShouldPopulateClassNameAndName() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "eventEvaluator", attrs);

        // assert
        assertTrue("Returned model should be an EventEvaluatorModel",
                   model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        // The getters are defined in the superclass NamedComponentModel (not shown
        // in the excerpt but part of the real library).  They are safe to use.
        assertEquals("com.example.MyEvaluator", eem.getClassName());
        assertEquals("myEvaluator", eem.getName());
    }

    @Test
    public void buildCurrentModelShouldHandleMissingClassAttribute() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        // only name attribute is supplied
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "onlyName");

        // act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "eventEvaluator", attrs);

        // assert
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        assertNull("Class name should be null when CLASS_ATTRIBUTE is absent",
                   eem.getClassName());
        assertEquals("onlyName", eem.getName());
    }

    @Test
    public void buildCurrentModelShouldHandleMissingNameAttribute() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        // only class attribute is supplied
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NoName");

        // act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "eventEvaluator", attrs);

        // assert
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        assertEquals("com.example.NoName", eem.getClassName());
        assertNull("Name should be null when NAME_ATTRIBUTE is absent", eem.getName());
    }

    @Test
    public void buildCurrentModelShouldIgnoreIrrelevantAttributes() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Irrelevant");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "irrelevantName");
        attrs.addAttribute("", "", "someOtherAttr", "CDATA", "someValue");

        // act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "eventEvaluator", attrs);

        // assert
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        assertEquals("com.example.Irrelevant", eem.getClassName());
        assertEquals("irrelevantName", eem.getName());
        // No public API to check the ignored attribute – test passes if no exception occurs.
    }

    /**
     * ----------------------------------------------------------------------
     * Tests for {@link EventEvaluatorAction#validPreconditions}
     * ----------------------------------------------------------------------
     */

    @Test
    public void validPreconditionsShouldReturnTrueWhenNameAttributeIsPresent() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "validName");

        // act
        boolean result = action.validPreconditions(createInterpretationContext(),
                                                   "eventEvaluator", attrs);

        // assert
        assertTrue("validPreconditions should be true when NAME_ATTRIBUTE is supplied", result);
    }

    @Test
    public void validPreconditionsShouldReturnFalseWhenNameAttributeIsMissing() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty – no NAME_ATTRIBUTE

        // act
        boolean result = action.validPreconditions(createInterpretationContext(),
                                                   "eventEvaluator", attrs);

        // assert
        assertFalse("validPreconditions should be false when NAME_ATTRIBUTE is missing", result);
    }

    @Test
    public void validPreconditionsShouldHandleNullAttributesGracefully() {
        // arrange
        EventEvaluatorAction action = new EventEvaluatorAction();

        // act & assert – the method is expected not to throw NPE and to return false
        boolean result = action.validPreconditions(createInterpretationContext(),
                                                   "eventEvaluator", null);

        assertFalse("validPreconditions should return false when attributes are null", result);
    }

    /**
     * ----------------------------------------------------------------------
     * Additional sanity tests
     * ----------------------------------------------------------------------
     */

    @Test
    public void buildCurrentModelShouldNeverReturnNull() {
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty attributes

        Model model = action.buildCurrentModel(createInterpretationContext(),
                                                "eventEvaluator", attrs);
        assertNotNull("buildCurrentModel must never return null", model);
    }
}
