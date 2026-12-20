package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateClassAttribute_2_SBTest {

    @Test
    public void testValidateClassAttribute() throws Exception {
        // ----- set‑up mocks ----------------------------------------------------
        // Mock a ContextAware to capture error messages
        ContextAware contextAwareMock = mock(ContextAware.class);

        // Mock the SaxEventInterpretationContext that holds the attribute map
        SaxEventInterpretationContext saxMock = mock(SaxEventInterpretationContext.class);

        // Mock Attributes (required by the PreconditionValidator constructor)
        Attributes attributesMock = mock(Attributes.class);

        // ----- create validator ------------------------------------------------
        // The constructor of PreconditionValidator expects:
        //   ContextAware, SaxEventInterpretationContext, element name, Attributes
        PreconditionValidator validator = new PreconditionValidator(
                contextAwareMock,
                saxMock,
                "dummyElement",
                attributesMock
        );

        // ----- 1) attribute present – no error should be reported ----------------
        Map<String, Object> attrMap = new HashMap<>();
        attrMap.put(Action.CLASS_ATTRIBUTE, "java.lang.String"); // a valid class name
        when(saxMock.getObjectMap()).thenReturn(attrMap);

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
        // (the same saxMock is still used, its getObjectMap will now return an empty map)
        validator.validateClassAttribute();

        // Verify that an error containing the expected text was added
        verify(contextAwareMock, times(1)).addError(contains("Missing class attribute"));
    }
}
