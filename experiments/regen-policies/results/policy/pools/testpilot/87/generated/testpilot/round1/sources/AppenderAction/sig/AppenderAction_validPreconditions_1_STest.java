package ch.qos.logback.core.joran.action;

// ch.qos.logback.core.joran.action.AppenderAction
// protected boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attributes)

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Create the action under test
        AppenderAction action = new AppenderAction();

        // Mock the interpretation context – the method only queries getModel()
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Model dummyModel = Mockito.mock(Model.class);
        Mockito.when(ic.getModel()).thenReturn(dummyModel);

        // Mock Attributes – the current implementation of validPreconditions does not
        // depend on them, but we provide a mock to satisfy the signature.
        Attributes attrs = Mockito.mock(Attributes.class);

        // 1. When the supplied name is null the method must reject the pre‑condition.
        boolean resultWhenNameIsNull = action.validPreconditions(ic, null, attrs);
        assertFalse("validPreconditions should return false when the appender name is null", resultWhenNameIsNull);

        // 2. When a non‑null name is supplied the method should accept the pre‑condition.
        boolean resultWhenNameIsPresent = action.validPreconditions(ic, "myAppender", attrs);
        assertTrue("validPreconditions should return true for a valid (non‑null) appender name", resultWhenNameIsPresent);
    }
}
