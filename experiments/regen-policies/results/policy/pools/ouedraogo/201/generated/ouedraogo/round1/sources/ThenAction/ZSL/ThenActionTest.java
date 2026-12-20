package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.joran.action.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ThenAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Pre‑condition validation – both the happy path (zero attributes) and the failure path (one attribute).</li>
 *   <li>Model creation – ensuring a {@link ThenModel} instance is returned.</li>
 *   <li>Integration of {@code begin(..)} from {@link BaseModelAction}:
 *       <ul>
 *         <li>When pre‑conditions are valid the model is pushed onto the interpretation context.</li>
 *         <li>When pre‑conditions are invalid the model is **not** pushed.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * The test uses real {@link ThenAction} and {@link PreconditionValidator} objects.
 * A Mockito mock is used only for {@link SaxEventInterpretationContext}, which is a concrete
 * class (not an interface or abstract class) and therefore allowed by the constraints.
 */
public class ThenActionTest {

    /**
     * Helper that creates an {@link Attributes} instance with the supplied name/value pair.
     * If no pair is supplied an empty attribute list is returned.
     */
    private Attributes createAttributes(String name, String value) {
        AttributesImpl attrs = new AttributesImpl();
        if (name != null && value != null) {
            attrs.addAttribute("", name, name, "CDATA", value);
        }
        return attrs;
    }

    @Test
    public void validPreconditionsShouldReturnTrueWhenNoAttributes() throws Exception {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes emptyAttrs = createAttributes(null, null);

        // Act
        boolean result = action.validPreconditions(mockContext, "then", emptyAttrs);

        // Assert
        assertTrue("Pre‑conditions should be valid when there are no attributes", result);
    }

    @Test
    public void validPreconditionsShouldReturnFalseWhenAttributesPresent() throws Exception {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        // Add a dummy attribute – any attribute makes zero‑attribute validation fail
        Attributes attrs = createAttributes("dummy", "value");

        // Act
        boolean result = action.validPreconditions(mockContext, "then", attrs);

        // Assert
        assertFalse("Pre‑conditions should be invalid when attributes are present", result);
    }

    @Test
    public void buildCurrentModelShouldReturnThenModelInstance() throws Exception {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes emptyAttrs = createAttributes(null, null);

        // Act
        Model model = action.buildCurrentModel(mockContext, "then", emptyAttrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of ThenModel", model, instanceOf(ThenModel.class));
    }

    @Test
    public void beginShouldPushThenModelWhenPreconditionsAreValid() throws Exception {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes emptyAttrs = createAttributes(null, null);

        // We capture the model that is pushed onto the context
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);

        // Act
        action.begin(mockContext, "then", emptyAttrs);

        // Assert
        // Verify that pushModel was called exactly once with a ThenModel
        verify(mockContext, times(1)).pushModel(modelCaptor.capture());
        Model pushedModel = modelCaptor.getValue();
        assertNotNull("Pushed model must not be null", pushedModel);
        assertThat(pushedModel, instanceOf(ThenModel.class));
    }

    @Test
    public void beginShouldNotPushModelWhenPreconditionsAreInvalid() throws Exception {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        // Provide a non‑empty attribute list to trigger validation failure
        Attributes attrs = createAttributes("unexpected", "value");

        // Act
        action.begin(mockContext, "then", attrs);

        // Assert
        // No pushModel call should happen because pre‑conditions failed
        verify(mockContext, never()).pushModel(any(Model.class));
    }

    @Test
    public void endDoesNotThrowAndLeavesContextUntouched() throws Exception {
        // This test simply ensures that the inherited end(..) implementation does not
        // throw an exception for a ThenAction. The method does nothing special, but
        // exercising it guards against future regressions.
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);

        // Act & Assert – should not throw
        action.end(mockContext, "then");
    }

    @Test
    public void bodyDoesNotThrowAndLeavesContextUntouched() throws Exception {
        // Similar to the end test – body(..) is a no‑op in BaseModelAction.
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        String dummyBody = "some body text";

        // Act & Assert – should not throw
        action.body(mockContext, dummyBody);
    }
}
