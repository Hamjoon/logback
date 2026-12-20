package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerActionTest {

    private StatusListenerAction action;
    private SaxEventInterpretationContext interpretationContext;
    private SaxEventInterpreter mockInterpreter;
    private org.slf4j.Logger mockLogger; // not used, just to have a concrete Context

    @Before
    public void setUp() {
        // Create a concrete (mocked) Context – Context is a class, not an interface,
        // so Mockito can create a mock instance without breaking the rule.
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        // Mock the SaxEventInterpreter – it is only needed for the constructor.
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        // Build the interpretation context used by the action.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the action under test.
        action = new StatusListenerAction();
        // The action inherits ContextAwareBase, therefore we need to give it a context
        // so that any internal logging does not throw NPE.
        action.setContext(mockContext);
    }

    /**
     * Verify that {@link StatusListenerAction#validPreconditions}
     * returns {@code false} when the required {@code class} attribute is missing
     * or empty, and {@code true} when it is present.
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // 1. Missing class attribute – the method should return false.
        // --------------------------------------------------------------------
        AttributesImpl missingClassAttrs = new AttributesImpl(); // no attributes at all
        boolean resultMissing = action.validPreconditions(interpretationContext, "statusListener", missingClassAttrs);
        assertFalse("validPreconditions should be false when class attribute is missing", resultMissing);

        // --------------------------------------------------------------------
        // 2. Empty class attribute – also considered invalid.
        // --------------------------------------------------------------------
        AttributesImpl emptyClassAttrs = new AttributesImpl();
        emptyClassAttrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   "); // all‑space value
        boolean resultEmpty = action.validPreconditions(interpretationContext, "statusListener", emptyClassAttrs);
        assertFalse("validPreconditions should be false when class attribute is empty/blank", resultEmpty);

        // --------------------------------------------------------------------
        // 3. Proper class attribute – the method should return true.
        // --------------------------------------------------------------------
        AttributesImpl properAttrs = new AttributesImpl();
        properAttrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.status.OnErrorStatusListener");
        boolean resultOk = action.validPreconditions(interpretationContext, "statusListener", properAttrs);
        assertTrue("validPreconditions should be true when a non‑empty class attribute is supplied", resultOk);
    }

    /**
     * Verify that {@link StatusListenerAction#buildCurrentModel}
     * creates a {@link StatusListenerModel} and correctly copies the
     * {@code class} attribute into the model.
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // Prepare attributes with a known class name.
        final String expectedClassName = "ch.qos.logback.core.status.OnErrorStatusListener";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // Invoke the protected method (accessible because the test class is in the same package).
        Model model = action.buildCurrentModel(interpretationContext, "statusListener", attrs);

        // --------------------------------------------------------------------
        // The returned model must be a StatusListenerModel.
        // --------------------------------------------------------------------
        assertThat("The model created by buildCurrentModel must be a StatusListenerModel",
                model, instanceOf(StatusListenerModel.class));

        // --------------------------------------------------------------------
        // Verify that the class name stored in the model matches the attribute.
        // The class name field lives in ComponentModel (the superclass of
        // StatusListenerModel).  We access it via reflection because the getter
        // is not part of the public API.
        // --------------------------------------------------------------------
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals("The className stored in the model must equal the attribute value",
                expectedClassName, actualClassName);
    }

    /**
     * A sanity check that the default fields of {@link StatusListenerAction}
     * are initialised as documented.
     */
    @Test
    public void testDefaultFieldValues() {
        assertFalse("inError should be false by default", action.inError);
        assertNull("effectivelyAdded should be null by default", action.effectivelyAdded);
        assertNull("statusListener should be null by default", action.statusListener);
    }
}
