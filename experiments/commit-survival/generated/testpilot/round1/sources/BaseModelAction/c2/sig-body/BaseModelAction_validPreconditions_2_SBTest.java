package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code validPreconditions} method
     * and captures any error messages produced by {@code addError}.
     */
    private static class TestableBaseModelAction extends BaseModelAction {
        private String lastErrorMessage = null;

        @Override
        protected void addError(String msg) {
            // capture the error message for assertions
            lastErrorMessage = msg;
        }

        public boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return validPreconditions(ctx, name, attrs);
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks for the parameters required by the method
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String elementName = "someElement";

        TestableBaseModelAction action = new TestableBaseModelAction();

        // --------------------------------------------------------------------
        // Scenario 1: model is null → pre‑condition should fail and an error be recorded
        // --------------------------------------------------------------------
        // (the model field is inherited as protected, it is null by default)
        boolean resultWhenModelNull = action.invokeValidPreconditions(mockCtx, elementName, mockAttrs);
        assertFalse("validPreconditions should return false when model is null", resultWhenModelNull);
        assertNotNull("An error message should be recorded when model is null", action.getLastErrorMessage());
        assertTrue("Error message should contain the element name",
                action.getLastErrorMessage().contains(elementName));

        // --------------------------------------------------------------------
        // Scenario 2: model is non‑null → pre‑condition should succeed and no new error
        // --------------------------------------------------------------------
        // Reset the captured error to ensure we can detect a new one (if any)
        action.lastErrorMessage = null;
        // inject a dummy model instance
        Model dummyModel = Mockito.mock(Model.class);
        action.model = dummyModel; // direct access because the field is protected

        boolean resultWhenModelPresent = action.invokeValidPreconditions(mockCtx, elementName, mockAttrs);
        assertTrue("validPreconditions should return true when model is set", resultWhenModelPresent);
        assertNull("No error message should be recorded when model is present", action.getLastErrorMessage());
    }
}
