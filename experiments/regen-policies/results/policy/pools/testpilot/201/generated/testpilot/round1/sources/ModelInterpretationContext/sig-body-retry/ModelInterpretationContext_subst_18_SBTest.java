package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_subst_18_SBTest {

    @Test
    public void testSubst() throws Exception {
        // ---------- test substitution with a non‑null reference ----------
        // mock the helper that performs the actual variable substitution
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.subst("Hello ${name}")).thenReturn("Hello World");

        // create a mock Context required by the ModelInterpretationContext constructor
        Context mockContext = mock(Context.class);

        // create a real context and inject the mock helper via reflection
        ModelInterpretationContext realCtx = new ModelInterpretationContext(mockContext);
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(realCtx, mockHelper);

        // spy on the context to verify that addInfo is called
        ModelInterpretationContext ctxSpy = Mockito.spy(realCtx);

        // invoke the method under test
        String result = ctxSpy.subst("Hello ${name}");

        // verify the returned value is the substituted one
        assertEquals("Hello World", result);

        // verify that an informational message was logged
        verify(ctxSpy).addInfo("value \"Hello World\" substituted for \"Hello ${name}\"");

        // ---------- test behaviour when the reference is null ----------
        // mock helper for null input
        VariableSubstitutionsHelper mockHelperNull = mock(VariableSubstitutionsHelper.class);
        when(mockHelperNull.subst(null)).thenReturn(null);

        // another mock Context for the second instance
        Context mockContextNull = mock(Context.class);

        ModelInterpretationContext realCtxNull = new ModelInterpretationContext(mockContextNull);
        Field helperFieldNull = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperFieldNull.setAccessible(true);
        helperFieldNull.set(realCtxNull, mockHelperNull);

        ModelInterpretationContext ctxSpyNull = Mockito.spy(realCtxNull);

        // invoke with null
        String nullResult = ctxSpyNull.subst(null);

        // result should be null
        assertNull(nullResult);

        // no info should be logged for a null reference
        verify(ctxSpyNull, never()).addInfo(anyString());
    }
}
