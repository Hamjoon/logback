package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        // The action does not use the Attributes instance for this test, but we need a non‑null value.
        Attributes attrs = mock(Attributes.class);
        String elementName = "myImplicitElement";

        ImplicitModelAction action = new ImplicitModelAction();

        // Act
        action.begin(ctx, elementName, attrs);

        // Assert
        // Capture the object that was pushed onto the context stack.
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        verify(ctx, times(1)).pushObject(pushCaptor.capture());

        Object pushed = pushCaptor.getValue();
        assertTrue("Pushed object should be an ImplicitModel", pushed instanceof ImplicitModel);
        ImplicitModel model = (ImplicitModel) pushed;

        // The model's name must be the element name supplied to begin().
        assertThat(model.getName(), is(elementName));

        // Verify that the same model instance was also added to the context via addModel().
        ArgumentCaptor<ImplicitModel> addModelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(ctx, times(1)).addModel(addModelCaptor.capture());
        assertSame("addModel should receive the same instance that was pushed", model, addModelCaptor.getValue());
    }
}
