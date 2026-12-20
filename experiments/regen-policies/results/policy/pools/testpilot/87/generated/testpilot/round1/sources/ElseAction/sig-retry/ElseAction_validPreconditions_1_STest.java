package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ElseAction_validPreconditions_1_STest {

    /**
     * The {@code ElseAction#validPreconditions} method should return {@code true}
     * when the supplied {@link Attributes} object is empty (i.e. the <else>
     * element has no attributes) and {@code false} otherwise.  In the latter
     * case an error message must be recorded via {@code addError(String)}.
     *
     * This test covers both branches in a single {@code @Test} method.
     */
    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange – a spyable ElseAction that records error messages.
        // -----------------------------------------------------------------
        class TestElseAction extends ElseAction {
            private final List<String> errors = new ArrayList<>();

            @Override
            public void addError(String msg) {   // must be public – cannot reduce visibility
                errors.add(msg);
            }

            List<String> getErrors() {
                return errors;
            }
        }

        TestElseAction elseAction = new TestElseAction();

        // Mocked interpretation context – not used by the method under test,
        // but required by the signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // Scenario 1: No attributes – should be valid.
        // -----------------------------------------------------------------
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);

        boolean resultEmpty = elseAction.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", resultEmpty);
        assertTrue("No error should be recorded for an empty attribute list", elseAction.getErrors().isEmpty());

        // -----------------------------------------------------------------
        // Scenario 2: At least one attribute – should be invalid.
        // -----------------------------------------------------------------
        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        // The name/value of the attribute are irrelevant for the logic,
        // but we stub them to avoid unexpected NullPointerExceptions.
        Mockito.when(nonEmptyAttrs.getLocalName(Mockito.anyInt())).thenReturn("dummy");
        Mockito.when(nonEmptyAttrs.getValue(Mockito.anyInt())).thenReturn("value");

        boolean resultNonEmpty = elseAction.validPreconditions(ctx, "else", nonEmptyAttrs);
        assertFalse("validPreconditions should return false when attributes are present", resultNonEmpty);
        assertEquals("Exactly one error should be recorded for non‑empty attributes", 1, elseAction.getErrors().size());
        assertTrue("Error message should mention that <else> does not accept attributes",
                elseAction.getErrors().get(0).toLowerCase().contains("does not accept any attributes"));
    }
}
