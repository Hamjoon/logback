package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PreconditionValidator_validateRefAttribute_5_STest {

    /**
     * Tests {@link PreconditionValidator#validateRefAttribute()} for the three
     * relevant situations:
     * <ul>
     *   <li>the attribute value is {@code null} – an error about a missing attribute is reported</li>
     *   <li>the attribute value is non‑null but the referenced object is not present – an error about a missing object is reported</li>
     *   <li>the attribute value is non‑null and the referenced object exists – no error is reported</li>
     * </ul>
     */
    @Test
    public void testValidateRefAttribute() {
        // Mock the interpretation context – its getObjectMap() method will be stubbed.
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        Mockito.when(ic.getObjectMap()).thenReturn(objectMap);

        // -----------------------------------------------------------------
        // 1. attribute value is null → expect a "missing attribute" error.
        // -----------------------------------------------------------------
        TestableValidator validatorMissingAttr = new TestableValidator(ic, "ref", null);
        validatorMissingAttr.validateRefAttribute();
        List<String> errors1 = validatorMissingAttr.getErrors();
        assertEquals("Exactly one error should be reported for a missing attribute", 1, errors1.size());
        assertTrue("Error message should mention the missing attribute name",
                errors1.get(0).toLowerCase().contains("missing"));

        // -----------------------------------------------------------------
        // 2. attribute value is non‑null but object is absent → expect a "could not find object" error.
        // -----------------------------------------------------------------
        TestableValidator validatorMissingObj = new TestableValidator(ic, "ref", "unknownRef");
        validatorMissingObj.validateRefAttribute();
        List<String> errors2 = validatorMissingObj.getErrors();
        assertEquals("Exactly one error should be reported for an unknown reference", 1, errors2.size());
        assertTrue("Error message should mention the unknown reference name",
                errors2.get(0).toLowerCase().contains("could not find"));

        // -----------------------------------------------------------------
        // 3. attribute value is non‑null and object exists → expect no errors.
        // -----------------------------------------------------------------
        Object existingObject = new Object();
        objectMap.put("knownRef", existingObject);
        TestableValidator validatorValid = new TestableValidator(ic, "ref", "knownRef");
        validatorValid.validateRefAttribute();
        List<String> errors3 = validatorValid.getErrors();
        assertTrue("No errors should be reported when the reference is valid", errors3.isEmpty());
    }

    /**
     * A thin subclass of {@link PreconditionValidator} that captures error messages
     * instead of delegating them to the real {@link ch.qos.logback.core.spi.StatusManager}.
     */
    private static class TestableValidator extends PreconditionValidator {
        private final List<String> errors = new ArrayList<>();

        TestableValidator(SaxEventInterpretationContext ic, String attributeName, String attributeValue) {
            super(ic, attributeName, attributeValue);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        List<String> getErrors() {
            return errors;
        }
    }
}
