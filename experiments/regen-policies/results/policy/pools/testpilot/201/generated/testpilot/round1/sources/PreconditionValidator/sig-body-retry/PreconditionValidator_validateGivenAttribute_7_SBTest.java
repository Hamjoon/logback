package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link PreconditionValidator#validateGivenAttribute(String)}.
 */
public class PreconditionValidator_validateGivenAttribute_7_SBTest {

    /**
     * Verifies that {@code validateGivenAttribute} marks the validator as invalid
     * and reports a missing‑attribute error when the attribute is considered invalid,
     * and that it leaves the validator valid when the attribute is valid.
     */
    @Test
    public void testValidateGivenAttribute() {
        // --------------------------------------------------------------------
        // Setup a mock interpretation context – the validator only uses it to
        // report errors, we do not need any real behaviour.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext mockIcn = mock(SaxEventInterpretationContext.class);
        ContextAware mockContextAware = mock(ContextAware.class);
        Attributes mockAttributes = mock(Attributes.class);

        // --------------------------------------------------------------------
        // Helper subclass that lets us decide which attribute names are "invalid".
        // --------------------------------------------------------------------
        class TestableValidator extends PreconditionValidator {
            private final Set<String> invalidAttributes;

            TestableValidator(ContextAware ca,
                              SaxEventInterpretationContext ic,
                              String elementName,
                              Attributes attrs,
                              Set<String> invalidAttributes) {
                super(ca, ic, elementName, attrs);
                this.invalidAttributes = invalidAttributes;
            }

            @Override
            public boolean isInvalidAttribute(String attributeName) {
                return invalidAttributes.contains(attributeName);
            }
        }

        // --------------------------------------------------------------------
        // Scenario 1 – attribute is invalid → validator becomes invalid and
        // addMissingAttributeError is invoked.
        // --------------------------------------------------------------------
        Set<String> invalidSet = new HashSet<>(Collections.singletonList("missingAttr"));
        TestableValidator validator1 = new TestableValidator(
                mockContextAware, mockIcn, "elem", mockAttributes, invalidSet);
        TestableValidator spyValidator1 = Mockito.spy(validator1);

        // invoke the method under test
        spyValidator1.validateGivenAttribute("missingAttr");

        // the validator must now be marked as invalid
        assertFalse("Validator should be invalid after an invalid attribute", spyValidator1.isValid());

        // the protected helper that records the error must have been called exactly once
        verify(spyValidator1, times(1)).addMissingAttributeError("missingAttr");

        // --------------------------------------------------------------------
        // Scenario 2 – attribute is valid → validator stays valid and no error is reported.
        // --------------------------------------------------------------------
        Set<String> emptySet = Collections.emptySet(); // no attribute is considered invalid
        TestableValidator validator2 = new TestableValidator(
                mockContextAware, mockIcn, "elem", mockAttributes, emptySet);
        TestableValidator spyValidator2 = Mockito.spy(validator2);

        // invoke the method under test with a "good" attribute name
        spyValidator2.validateGivenAttribute("presentAttr");

        // the validator must remain valid
        assertTrue("Validator should stay valid when attribute is valid", spyValidator2.isValid());

        // the error‑reporting method must never have been called
        verify(spyValidator2, never()).addMissingAttributeError(anyString());
    }
}
