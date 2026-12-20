package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateClassAttribute_2_SBTest {

    @Test
    public void testValidateClassAttribute() throws Exception {
        // ----- set‑up mocks ----------------------------------------------------
        // Mock the InterpretationContext that holds the attribute map
        InterpretationContext icMock = mock(InterpretationContext.class);
        // Mock the SaxEventInterpretationContext that returns the above icMock
        SaxEventInterpretationContext saxMock = mock(SaxEventInterpretationContext.class);
        when(saxMock.getInterpretationContext()).thenReturn(icMock);

        // Mock a ContextAware to capture error messages
        ContextAware contextAwareMock = mock(ContextAware.class);

        // ----- create validator and inject mocks -------------------------------
        PreconditionValidator validator = new PreconditionValidator();

        // The validator keeps the SaxEventInterpretationContext in a private field
        Field icField = PreconditionValidator.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(validator, saxMock);

        // The validator also keeps a ContextAware reference in a private field
        Field caField = PreconditionValidator.class.getDeclaredField("contextAware");
        caField.setAccessible(true);
        caField.set(validator, contextAwareMock);

        // ----- 1) attribute present – no error should be reported ----------------
        Map<String, Object> attrMap = new HashMap<>();
        attrMap.put(Action.CLASS_ATTRIBUTE, "java.lang.String"); // a valid class name
        when(icMock.getObjectMap()).thenReturn(attrMap);

        // invoke the method under test
        PreconditionValidator returned = validator.validateClassAttribute();

        // verify fluent API (the same instance is returned)
        assertSame("validateClassAttribute should return the same validator instance",
                validator, returned);

        // No error must have been added
        verify(contextAwareMock, never()).addError(anyString());

        // ----- 2) attribute missing – an error must be reported ----------------
        // clear the map to simulate missing attribute
        attrMap.clear();
        // (the same icMock is still used, its getObjectMap will now return an empty map)
        validator.validateClassAttribute();

        // Verify that an error containing the expected text was added
        verify(contextAwareMock, times(1)).addError(contains("Missing class attribute"));
    }
}
