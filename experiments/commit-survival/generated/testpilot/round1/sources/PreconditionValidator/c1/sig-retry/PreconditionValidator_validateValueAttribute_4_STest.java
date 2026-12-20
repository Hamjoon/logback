package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link PreconditionValidator#validateValueAttribute()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>It imported the non‑existent {@code ch.qos.logback.core.spi.StatusManager}
 *       (the correct class is {@code ch.qos.logback.core.status.StatusManager}).</li>
 *   <li>{@code PreconditionValidator} does not have a no‑arg constructor; it
 *       requires four arguments.</li>
 *   <li>The {@code setValue(String)} method does not exist; the value must be
 *       injected via reflection.</li>
 * </ul>
 *
 * <p>This version creates a concrete test subclass of {@code PreconditionValidator},
 * supplies the required constructor arguments (all mocked), sets the {@code value}
 * field via reflection, and verifies the behaviour of {@code validateValueAttribute()}
 * using a Mockito spy.</p>
 */
public class PreconditionValidator_validateValueAttribute_4_STest {

    /** Simple concrete subclass used only for testing. */
    private static class TestValidator extends PreconditionValidator {
        TestValidator(ContextAware parent,
                      SaxEventInterpretationContext context,
                      String elementName,
                      Attributes attributes) {
            super(parent, context, elementName, attributes);
        }
    }

    /**
     * Tests {@link PreconditionValidator#validateValueAttribute()} for both the
     * error case (missing/empty value) and the success case (non‑empty value).
     *
     * @throws Exception if reflection on the private {@code valid} or {@code value}
     *                   fields fails
     */
    @Test
    public void testValidateValueAttribute() throws Exception {
        // --------------------------------------------------------------------
        // Mock the infrastructure required by PreconditionValidator.
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ContextAware mockParent = mock(ContextAware.class);
        SaxEventInterpretationContext mockSaxContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);

        // --------------------------------------------------------------------
        // 1) Missing value attribute – validator should be marked invalid and
        //    an error must be added.
        // --------------------------------------------------------------------
        TestValidator missingValueValidator = new TestValidator(
                mockParent, mockSaxContext, "testElement", mockAttributes);
        missingValueValidator.setContext(mockContext); // required for addError(...)
        // (value field stays null)

        // Spy to be able to verify the protected addError(...) call.
        TestValidator spyMissing = Mockito.spy(missingValueValidator);
        spyMissing.validateValueAttribute();

        // Verify that addError(...) was invoked exactly once.
        verify(spyMissing, times(1)).addError(anyString());

        // The internal 'valid' flag must be false.
        assertFalse("Validator should be invalid when value is missing",
                getValidFlag(spyMissing));

        // --------------------------------------------------------------------
        // 2) Proper (non‑empty) value attribute – validator should stay valid and
        //    no error must be reported.
        // --------------------------------------------------------------------
        TestValidator properValueValidator = new TestValidator(
                mockParent, mockSaxContext, "testElement", mockAttributes);
        properValueValidator.setContext(mockContext);

        // Inject a non‑empty value via reflection (no public setter exists).
        setValueField(properValueValidator, "someNonEmptyValue");

        TestValidator spyProper = Mockito.spy(properValueValidator);
        spyProper.validateValueAttribute();

        // No error should be added for the second validator.
        verify(spyProper, never()).addError(anyString());

        // The internal 'valid' flag must be true.
        assertTrue("Validator should be valid when a non‑empty value is supplied",
                getValidFlag(spyProper));
    }

    /** Retrieves the private {@code valid} field from a {@link PreconditionValidator}. */
    private static boolean getValidFlag(PreconditionValidator validator) throws Exception {
        java.lang.reflect.Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        return validField.getBoolean(validator);
    }

    /** Sets the private {@code value} field of a {@link PreconditionValidator}. */
    private static void setValueField(PreconditionValidator validator, String value) throws Exception {
        java.lang.reflect.Field valueField = PreconditionValidator.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(validator, value);
    }
}
