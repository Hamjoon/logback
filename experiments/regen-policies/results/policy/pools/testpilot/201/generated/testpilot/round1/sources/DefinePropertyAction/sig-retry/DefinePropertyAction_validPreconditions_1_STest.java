package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefinePropertyAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class DefinePropertyAction_validPreconditions_1_STest {

    /**
     * A thin wrapper around {@link DefinePropertyAction} that makes the protected
     * {@code validPreconditions} method public for testing and captures any error
     * messages that the action reports via {@code addError}.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        private String errorMessage;

        @Override
        public void addError(String msg) {   // made public to match ContextAware's signature
            this.errorMessage = msg;
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                        String name,
                                        Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        String getErrorMessage() {
            return errorMessage;
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks required by the method signature
        SaxEventInterpretationContext icMock = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsMock = Mockito.mock(Attributes.class);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // -----------------------------------------------------------------
        // 1. Happy path – name and value are present → should return true
        // -----------------------------------------------------------------
        Mockito.when(attrsMock.getValue("value")).thenReturn("someValue");
        boolean resultHappy = action.callValidPreconditions(icMock, "myProp", attrsMock);
        assertTrue("validPreconditions should succeed when name and value are supplied", resultHappy);
        assertThat("No error should be recorded on success", action.getErrorMessage(), nullValue());

        // -----------------------------------------------------------------
        // 2. Missing name → should return false and record an error
        // -----------------------------------------------------------------
        // Reset error capture
        action.errorMessage = null;
        boolean resultMissingName = action.callValidPreconditions(icMock, null, attrsMock);
        assertFalse("validPreconditions should fail when name is null", resultMissingName);
        assertThat("Error message should mention missing name",
                action.getErrorMessage(), containsStringIgnoringCase("missing name"));

        // -----------------------------------------------------------------
        // 3. Missing value attribute → should return false and record an error
        // -----------------------------------------------------------------
        // Configure attributes to return null for "value"
        Mockito.when(attrsMock.getValue("value")).thenReturn(null);
        // Reset error capture
        action.errorMessage = null;
        boolean resultMissingValue = action.callValidPreconditions(icMock, "myProp", attrsMock);
        assertFalse("validPreconditions should fail when value attribute is missing", resultMissingValue);
        assertThat("Error message should mention missing value",
                action.getErrorMessage(), containsStringIgnoringCase("missing value"));
    }
}
