package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – a mock interpretation context (its behaviour is not used by the validator)
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // 1️⃣  Valid case – a correct, load‑able class name is supplied.
        // Use a class that is guaranteed to exist on the classpath.
        Attributes validAttrs = Mockito.mock(Attributes.class);
        Mockito.when(validAttrs.getValue("class"))
                .thenReturn("java.lang.String");

        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        boolean validResult = action.validPreconditions(mockContext, "validElement", validAttrs);
        assertTrue("validPreconditions should return true for a present class attribute", validResult);

        // 2️⃣  Missing class attribute – validator should mark the pre‑condition as invalid.
        Attributes missingAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingAttrs.getValue("class")).thenReturn(null);

        boolean missingResult = action.validPreconditions(mockContext, "missingClass", missingAttrs);
        assertFalse("validPreconditions should return false when the class attribute is missing", missingResult);

        // 3️⃣  Invalid class name – the current implementation only checks for the presence
        // of the attribute, not whether the class can actually be loaded, so it still returns true.
        Attributes invalidAttrs = Mockito.mock(Attributes.class);
        Mockito.when(invalidAttrs.getValue("class")).thenReturn("non.existent.FakeClass");

        boolean invalidResult = action.validPreconditions(mockContext, "invalidClass", invalidAttrs);
        assertTrue("validPreconditions returns true as long as the class attribute is present", invalidResult);
    }
}
