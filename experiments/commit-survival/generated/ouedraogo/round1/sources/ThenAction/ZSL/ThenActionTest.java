package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThenActionTest {

    /**
     * Helper method to create a SaxEventInterpretationContext with the minimal
     * required constructor arguments (both can be {@code null} for the purpose
     * of these unit tests).
     */
    private SaxEventInterpretationContext createContext() {
        // The constructor accepts a Context and a SaxEventInterpreter.
        // Passing {@code null} is acceptable for the isolated tests that do
        // not depend on those collaborators.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true} when the
     * element has **no** attributes.
     */
    @Test
    public void validPreconditions_shouldReturnTrueWhenNoAttributes() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();
        AttributesImpl emptyAttrs = new AttributesImpl(); // zero attributes

        // Act
        boolean result = action.validPreconditions(ic, "then", emptyAttrs);

        // Assert
        assertTrue("Preconditions should be valid when there are no attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false} when the
     * element contains at least one attribute.  The {@link PreconditionValidator}
     * used by {@code ThenAction} checks for a *zero‑attribute* rule.
     */
    @Test
    public void validPreconditions_shouldReturnFalseWhenAttributesPresent() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "someValue"); // one attribute

        // Act
        boolean result = action.validPreconditions(ic, "then", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when attributes are present", result);
    }

    /**
     * The {@code buildCurrentModel} method must create a fresh {@link ThenModel}
     * instance each time it is invoked.
     */
    @Test
    public void buildCurrentModel_shouldReturnThenModelInstance() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();
        AttributesImpl emptyAttrs = new AttributesImpl();

        // Act
        Model model = action.buildCurrentModel(ic, "then", emptyAttrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of ThenModel", model, instanceOf(ThenModel.class));
    }

    /**
     * When {@code begin} is called with valid pre‑conditions (i.e. no attributes),
     * the action should push a {@link ThenModel} onto the interpretation context's
     * model stack.
     */
    @Test
    public void begin_shouldPushThenModelWhenPreconditionsAreValid() throws ActionException {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();
        AttributesImpl emptyAttrs = new AttributesImpl();

        // Pre‑condition sanity check
        assertTrue(action.validPreconditions(ic, "then", emptyAttrs));

        // Act
        action.begin(ic, "then", emptyAttrs);

        // Assert
        assertFalse("Model stack should not be empty after a successful begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertNotNull("Top model on the stack should not be null", top);
        assertThat("Top model should be a ThenModel", top, instanceOf(ThenModel.class));
    }

    /**
     * When {@code begin} is called with invalid pre‑conditions (i.e. any attribute
     * present), the action is expected to throw an {@link ActionException}
     * and **must not** modify the model stack.
     */
    @Test
    public void begin_shouldThrowActionExceptionWhenPreconditionsAreInvalid() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // Pre‑condition sanity check
        assertFalse(action.validPreconditions(ic, "then", attrs));

        // Act & Assert
        try {
            action.begin(ic, "then", attrs);
            fail("Expected ActionException because preconditions are invalid");
        } catch (ActionException e) {
            // Expected path – verify that the model stack has not been altered.
            assertTrue("Model stack must remain empty after a failed begin()", ic.isModelStackEmpty());
        }
    }

    /**
     * The {@code body} and {@code end} methods are inherited from {@link BaseModelAction}
     * and are not overridden in {@code ThenAction}.  They should delegate to the
     * superclass without side effects for a {@code ThenAction}.  This test simply
     * ensures that invoking them does not throw unexpected exceptions.
     */
    @Test
    public void bodyAndEnd_shouldNotThrowWhenInvoked() throws ActionException {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ic = createContext();

        // Act & Assert – calling body with a dummy string should be safe
        action.body(ic, "some body text");

        // Act & Assert – calling end with the element name should be safe
        action.end(ic, "then");
    }
}
