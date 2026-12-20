package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // mock the parent Model that should receive the new ImplicitModel
        Model parentModel = mock(Model.class);

        // mock the interpretation context – it will return the parent model on peek
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        when(ic.peekObject()).thenReturn(parentModel);

        // create a simple Attributes instance with a "type" attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "type", "type", "CDATA", "my.custom.Type");

        // the action under test
        ImplicitModelAction action = new ImplicitModelAction();

        // ----- act -----------------------------------------------------------
        action.begin(ic, "implicitModel", attrs);

        // ----- assert --------------------------------------------------------
        // capture the ImplicitModel that was added to the parent model
        ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(parentModel, times(1)).addImplicitModel(modelCaptor.capture());

        ImplicitModel capturedImplicitModel = modelCaptor.getValue();
        assertNotNull("ImplicitModel should have been created", capturedImplicitModel);
        // the type attribute should have been transferred to the model
        assertThat(capturedImplicitModel.getType(), is("my.custom.Type"));

        // verify that the same instance was pushed onto the interpretation context stack
        verify(ic, times(1)).pushObject(capturedImplicitModel);
    }
}
