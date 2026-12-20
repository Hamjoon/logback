package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and the SAX attributes
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Act: invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        action.begin(ctx, "myImplicitModel", attrs);

        // Assert: verify that a new ImplicitModel was pushed onto the context stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(ctx).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be an ImplicitModel", pushed instanceof ImplicitModel);

        ImplicitModel model = (ImplicitModel) pushed;
        assertEquals("Model name should match the element name passed to begin()", "myImplicitModel", model.getName());
    }
}
