package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEvent;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() {
        // Arrange ------------------------------------------------------------
        // a minimal Logback context
        Context context = new ContextBase();

        // required collaborators for SaxEventInterpreter
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();               // default instance
        List<SaxEvent> eventList = new ArrayList<>();              // empty event list

        // the interpreter under test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, mockRuleStore, elementPath, eventList);

        // mock Action and Attributes
        Action mockAction = mock(Action.class);
        Attributes mockAttributes = mock(Attributes.class);
        String tagName = "sampleTag";

        // Act ----------------------------------------------------------------
        interpreter.callBeginAction(mockAction, tagName, mockAttributes);

        // Assert -------------------------------------------------------------
        // capture the SaxEventInterpretationContext passed to the Action
        ArgumentCaptor<SaxEventInterpretationContext> ctxCaptor =
                ArgumentCaptor.forClass(SaxEventInterpretationContext.class);

        verify(mockAction, times(1)).begin(
                ctxCaptor.capture(),
                eq(tagName),
                eq(mockAttributes));

        // verify that the captured interpretation context wraps the same Context
        SaxEventInterpretationContext capturedCtx = ctxCaptor.getValue();
        assertSame("The Context inside the interpretation context should be the one supplied",
                context, capturedCtx.getContext());

        // No other interactions should have happened on the mock Action.
        verifyNoMoreInteractions(mockAction);
    }
}
