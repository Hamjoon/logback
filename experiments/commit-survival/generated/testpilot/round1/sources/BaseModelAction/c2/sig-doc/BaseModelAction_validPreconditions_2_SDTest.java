package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SDTest {

    @Test
    public void testValidPreconditions() {
        // Arrange: create a concrete instance of BaseModelAction (anonymous subclass)
        BaseModelAction defaultAction = new BaseModelAction() {
            // no override – we want to test the default implementation
        };
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "someElement";

        // Act: invoke the protected method via the concrete subclass
        boolean defaultResult = defaultAction.validPreconditions(mockContext, elementName, mockAttributes);

        // Assert: the default implementation should always return true
        assertTrue("BaseModelAction.validPreconditions should return true by default", defaultResult);

        // Now verify that a subclass overriding the method can change the outcome
        BaseModelAction overriddenAction = new BaseModelAction() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
                // Simulate a failing pre‑condition
                return false;
            }
        };

        boolean overriddenResult = overriddenAction.validPreconditions(mockContext, elementName, mockAttributes);
        assertFalse("Overridden validPreconditions should return false as defined", overriddenResult);
    }
}
