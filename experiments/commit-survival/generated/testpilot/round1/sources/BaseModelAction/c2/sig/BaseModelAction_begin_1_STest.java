package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);
        BaseModelAction action = new BaseModelAction();

        String elementName = "sampleElement";

        // Act
        action.begin(ic, elementName, attrs);

        // Assert
        // Capture the object that was pushed onto the interpretation context
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(ic, times(1)).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be a Model", pushed instanceof Model);
        Model model = (Model) pushed;

        // The model's name must be the element name supplied to begin()
        assertThat(model.getName(), is(elementName));

        // The action's protected field 'model' should reference the same instance
        assertSame("Action's internal model reference should be the same as the pushed model",
                model, action.model);
    }
}
