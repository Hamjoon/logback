package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThenActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ThenAction}
     * visible for testing.
     */
    private static class TestableThenAction extends ThenAction {
        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * only requires a {@code Context} and a {@code SaxEventInterpreter}; both
     * can safely be {@code null} for the purpose of these tests because the
     * code under test never dereferences them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenNoAttributes() {
        // Arrange
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0); // zero attributes

        // Act
        boolean result = action.invokeValidPreconditions(ctx, "then", attrs);

        // Assert
        assertTrue("validPreconditions must be true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenAttributesPresent() {
        // Arrange
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(1);
        Mockito.when(attrs.getQName(0)).thenReturn("dummy");
        Mockito.when(attrs.getValue(0)).thenReturn("value");

        // Act
        boolean result = action.invokeValidPreconditions(ctx, "then", attrs);

        // Assert
        assertFalse("validPreconditions must be false when at least one attribute is supplied", result);
    }

    @Test
    public void buildCurrentModel_ShouldReturnANewThenModelInstance() {
        // Arrange
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0); // attributes are irrelevant here

        // Act
        Model model1 = action.invokeBuildCurrentModel(ctx, "then", attrs);
        Model model2 = action.invokeBuildCurrentModel(ctx, "then", attrs);

        // Assert – type checks
        assertNotNull("buildCurrentModel must not return null", model1);
        assertThat("Returned model must be an instance of ThenModel", model1, instanceOf(ThenModel.class));

        // Assert – each call creates a distinct object
        assertNotSame("Two successive calls must produce distinct model instances", model1, model2);
    }

    @Test
    public void buildCurrentModel_ShouldNotInteractWithInterpretationContextStack() {
        // This test guarantees that the method does not push/pop anything on the context.
        // The context starts empty; after the call it must remain empty.

        // Arrange
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        assertTrue("Pre‑condition: model stack must be empty before the call", ctx.isModelStackEmpty());

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // Act
        action.invokeBuildCurrentModel(ctx, "then", attrs);

        // Assert
        assertTrue("buildCurrentModel must not modify the model stack", ctx.isModelStackEmpty());
    }
}
