package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ParamAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // ---------- SUCCESS CASE ----------
        // mock a parent Model
        Model parentModel = mock(Model.class);
        // mock the interpretation context to return the parent model
        SaxEventInterpretationContext ctxSuccess = mock(SaxEventInterpretationContext.class);
        when(ctxSuccess.peekObject()).thenReturn(parentModel);
        // mock attributes with both name and value present
        Attributes attrsSuccess = mock(Attributes.class);
        when(attrsSuccess.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn("myParam");
        when(attrsSuccess.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn("myValue");
        // spy the action to verify that no error is added
        ParamAction actionSuccess = spy(new ParamAction());

        boolean ok = actionSuccess.validPreconditions(ctxSuccess, "param", attrsSuccess);
        assertTrue("validPreconditions should return true when all pre‑conditions are satisfied", ok);
        verify(actionSuccess, never()).addError(anyString());

        // ---------- FAILURE CASE 1: missing parent ----------
        SaxEventInterpretationContext ctxNoParent = mock(SaxEventInterpretationContext.class);
        when(ctxNoParent.peekObject()).thenReturn(null);
        // reuse the good attributes
        ParamAction actionNoParent = spy(new ParamAction());

        boolean noParent = actionNoParent.validPreconditions(ctxNoParent, "param", attrsSuccess);
        assertFalse("validPreconditions should return false when there is no parent object", noParent);
        verify(actionNoParent).addError(contains("No parent object"));

        // ---------- FAILURE CASE 2: missing name attribute ----------
        Attributes attrsNoName = mock(Attributes.class);
        when(attrsNoName.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn(null);
        when(attrsNoName.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn("someValue");
        SaxEventInterpretationContext ctxWithParent = mock(SaxEventInterpretationContext.class);
        when(ctxWithParent.peekObject()).thenReturn(parentModel);
        ParamAction actionNoName = spy(new ParamAction());

        boolean noName = actionNoName.validPreconditions(ctxWithParent, "param", attrsNoName);
        assertFalse("validPreconditions should return false when the name attribute is missing", noName);
        verify(actionNoName).addError(contains("Missing name attribute"));

        // ---------- FAILURE CASE 3: missing value attribute ----------
        Attributes attrsNoValue = mock(Attributes.class);
        when(attrsNoValue.getValue(CoreConstants.NAME_ATTRIBUTE)).thenReturn("myParam");
        when(attrsNoValue.getValue(CoreConstants.VALUE_ATTRIBUTE)).thenReturn(null);
        ParamAction actionNoValue = spy(new ParamAction());

        boolean noValue = actionNoValue.validPreconditions(ctxWithParent, "param", attrsNoValue);
        assertFalse("validPreconditions should return false when the value attribute is missing", noValue);
        verify(actionNoValue).addError(contains("Missing value attribute"));
    }
}
