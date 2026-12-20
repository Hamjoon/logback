package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PreconditionValidator#getLocationSuffix()}.
 */
public class PreconditionValidator_getLocationSuffix_9_SBTest {

    @Test
    public void testGetLocationSuffix() throws Exception {
        // Arrange – mock the interpretation context to return a known line number
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(42);

        // Create the validator instance
        PreconditionValidator validator = new PreconditionValidator();

        // The Action base class (which PreconditionValidator extends) stores the tag and the
        // SaxEventInterpretationContext in protected fields.  The exact field names differ
        // between Logback versions (some use "ic", others "seic").  We set whichever exists.
        setFieldIfPresent(validator, "tag", "myTag");
        if (!setFieldIfPresent(validator, "seic", mockContext)) {
            // fallback for older Logback versions where the field is named "ic"
            setFieldIfPresent(validator, "ic", mockContext);
        }

        // Act – obtain the location suffix
        String suffix = validator.getLocationSuffix();

        // Assert – the suffix must contain the tag and the line number supplied by the mock
        assertEquals("See element [myTag] near line 42", suffix);
    }

    /**
     * Utility that sets a field via reflection if it exists.
     *
     * @return true if the field was found and set, false otherwise
     */
    private static boolean setFieldIfPresent(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
            return true;
        } catch (NoSuchFieldException e) {
            // field not present in the direct superclass – try the class itself
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return true;
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                // ignore – caller may try an alternative name
            }
        } catch (IllegalAccessException ignored) {
            // ignore – caller may try an alternative name
        }
        return false;
    }
}
