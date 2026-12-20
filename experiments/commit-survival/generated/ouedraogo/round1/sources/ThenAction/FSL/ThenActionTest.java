package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ThenActionTest {

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with the minimal
     * required constructor arguments (both can be {@code null} because the tests
     * never invoke methods that need a real {@link ch.qos.logback.core.Context}
     * or {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter} implementation).
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        // Act
        boolean valid = action.validPreconditions(ctx, "then", emptyAttrs);

        // Assert
        assertTrue("Preconditions should be valid when there are no attributes", valid);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesPresent() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl();
        // Add a single attribute – name/value do not matter for the validator
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        // Act
        boolean valid = action.validPreconditions(ctx, "then", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when attributes are supplied", valid);
    }

    @Test
    public void buildCurrentModel_returnsNonNullThenModelInstance() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Act
        Model model = action.buildCurrentModel(ctx, "then", emptyAttrs);

        // Assert
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of ThenModel", model instanceof ThenModel);
    }

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Act
        Model first = action.buildCurrentModel(ctx, "then", emptyAttrs);
        Model second = action.buildCurrentModel(ctx, "then", emptyAttrs);

        // Assert
        assertNotSame("Two successive calls must return different model objects", first, second);
        assertTrue(first instanceof ThenModel);
        assertTrue(second instanceof ThenModel);
    }

    @Test
    public void buildCurrentModelProducesModelThatCanBePushedOnContextStack() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Act
        Model model = action.buildCurrentModel(ctx, "then", emptyAttrs);
        ctx.pushModel(model);
        Model peeked = ctx.peekModel();

        // Assert
        assertSame("Model pushed onto the context stack should be the same instance returned by buildCurrentModel",
                model, peeked);
        assertFalse("A freshly created ThenModel should not be marked as skipped", model.isSkipped());
    }
}
