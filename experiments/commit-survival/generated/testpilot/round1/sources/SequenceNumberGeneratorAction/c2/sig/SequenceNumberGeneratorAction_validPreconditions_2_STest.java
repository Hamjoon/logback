package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_STest {

    /**
     * Exposes the protected {@code validPreconditions} method of {@link SequenceNumberGeneratorAction}
     * via an anonymous subclass.
     */
    private static class TestableAction extends SequenceNumberGeneratorAction {
        boolean callValidPreconditions(SaxEventInterpretationContext seic,
                                       String name,
                                       Attributes attributes) {
            return super.validPreconditions(seic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // 1. Positive case – the object on the interpretation context stack is a
        //    SequenceNumberGeneratorModel. The method should return true.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext seicPositive = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(seicPositive.peekObject()).thenReturn(new SequenceNumberGeneratorModel());

        Attributes attrs = Mockito.mock(Attributes.class); // attributes are not inspected by the method
        TestableAction action = new TestableAction();

        assertTrue("validPreconditions should succeed when the top object is a SequenceNumberGeneratorModel",
                action.callValidPreconditions(seicPositive, "anyName", attrs));

        // --------------------------------------------------------------------
        // 2. Negative case – the object on the stack is some other Model. The method
        //    should return false.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext seicNegative = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(seicNegative.peekObject()).thenReturn(new Model()); // generic model, not a SequenceNumberGeneratorModel

        assertFalse("validPreconditions should fail when the top object is not a SequenceNumberGeneratorModel",
                action.callValidPreconditions(seicNegative, "anyName", attrs));
    }
}
