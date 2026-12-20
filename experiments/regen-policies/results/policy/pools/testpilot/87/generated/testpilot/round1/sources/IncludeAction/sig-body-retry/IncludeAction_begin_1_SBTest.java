package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IncludeAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // ---------- common test data ----------
        // Attributes with only the optional attribute set
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "optional", "optional", "CDATA", "true");

        // ---------- scenario 1: empty model stack ----------
        SaxEventInterpretationContext ctxEmpty = mock(SaxEventInterpretationContext.class);
        when(ctxEmpty.isModelStackEmpty()).thenReturn(true);

        // Capture the model pushed onto the context
        ArgumentCaptor<Model> captorEmpty = ArgumentCaptor.forClass(Model.class);
        doNothing().when(ctxEmpty).pushModel(captorEmpty.capture());

        IncludeAction actionEmpty = new IncludeAction();

        // invoke begin
        actionEmpty.begin(ctxEmpty, "include", attrs);

        // verify pushModel was called exactly once
        verify(ctxEmpty, times(1)).pushModel(any(Model.class));

        // inspect the IncludeModel that was pushed
        Model pushedModelEmpty = captorEmpty.getValue();
        assertTrue(pushedModelEmpty instanceof IncludeModel);
        IncludeModel includeModelEmpty = (IncludeModel) pushedModelEmpty;

        // optional attribute should be set
        assertEquals("true", includeModelEmpty.getOptional());

        // line number should be non‑negative (the action always sets it)
        assertTrue(includeModelEmpty.getLineNumber() >= 0);

        // ---------- scenario 2: non‑empty model stack ----------
        // Mock a parent model
        Model parentModel = mock(Model.class);

        SaxEventInterpretationContext ctxNonEmpty = mock(SaxEventInterpretationContext.class);
        when(ctxNonEmpty.isModelStackEmpty()).thenReturn(false);
        when(ctxNonEmpty.peekModel()).thenReturn(parentModel);

        ArgumentCaptor<Model> captorNonEmpty = ArgumentCaptor.forClass(Model.class);
        doNothing().when(ctxNonEmpty).pushModel(captorNonEmpty.capture());

        IncludeAction actionNonEmpty = new IncludeAction();

        // invoke begin again with the same attributes
        actionNonEmpty.begin(ctxNonEmpty, "include", attrs);

        // verify pushModel was called exactly once for this context
        verify(ctxNonEmpty, times(1)).pushModel(any(Model.class));

        Model pushedModelNonEmpty = captorNonEmpty.getValue();
        assertTrue(pushedModelNonEmpty instanceof IncludeModel);
        IncludeModel includeModelNonEmpty = (IncludeModel) pushedModelNonEmpty;

        // optional attribute should still be set correctly
        assertEquals("true", includeModelNonEmpty.getOptional());

        // line number should be non‑negative
        assertTrue(includeModelNonEmpty.getLineNumber() >= 0);

        // parent model should be the mocked parent model (if the API exposes it)
        // we verify that the parent model was retrieved from the context
        verify(ctxNonEmpty, times(1)).peekModel();
    }
}
