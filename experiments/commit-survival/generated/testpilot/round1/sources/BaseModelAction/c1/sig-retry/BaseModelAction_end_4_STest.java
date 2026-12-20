package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BaseModelAction_end_4_STest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // child model that will be on top of the stack
        Model child = mock(Model.class);

        // parent model that will be just below the child on the stack
        Model parent = mock(Model.class);

        // mock the interpretation context to simulate a stack with child on top,
        // then parent after the child is popped.
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        // first call to peekObject() returns child, second call returns parent
        when(ic.peekObject()).thenReturn(child, parent);
        // popObject() does nothing (just a void method)
        doNothing().when(ic).popObject();

        // concrete instance of the abstract BaseModelAction (only end() is exercised)
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                              String elementName,
                                              Attributes attributes) {
                // not needed for this test
                return null;
            }
        };

        // ----- act -----------------------------------------------------------
        action.end(ic, "child");

        // ----- assert --------------------------------------------------------
        // verify that popObject() was invoked exactly once
        verify(ic, times(1)).popObject();

        // verify the order: peek child -> pop -> peek parent
        InOrder inOrder = inOrder(ic);
        inOrder.verify(ic).peekObject(); // child
        inOrder.verify(ic).popObject();
        inOrder.verify(ic).peekObject(); // parent

        // verify that the parent model received the child via addChild()
        verify(parent, times(1)).addChild(child);
    }
}
