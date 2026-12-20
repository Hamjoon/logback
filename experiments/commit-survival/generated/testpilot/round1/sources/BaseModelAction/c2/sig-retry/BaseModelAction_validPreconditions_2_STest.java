package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_STest {

    @Test
    public void testValidPreconditions() {
        // ----- scenario 1: model is present -> should return true -----
        TestAction actionWithModel = new TestAction();
        Model mockModel = Mockito.mock(Model.class);
        actionWithModel.setModel(mockModel); // set the protected field via the helper method

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        boolean resultWhenModelPresent = actionWithModel.publicValidPreconditions(
                mockContext, "someElement", mockAttributes);
        assertTrue("validPreconditions should return true when a model is set", resultWhenModelPresent);

        // ----- scenario 2: model is absent -> should return false -----
        TestAction actionWithoutModel = new TestAction(); // no model set
        boolean resultWhenModelAbsent = actionWithoutModel.publicValidPreconditions(
                mockContext, "someElement", mockAttributes);
        assertFalse("validPreconditions should return false when no model is set", resultWhenModelAbsent);
    }

    /**
     * Concrete subclass that simply exposes the protected {@code validPreconditions}
     * method for testing purposes and provides the minimal implementation required
     * by {@link BaseModelAction}.
     */
    private static class TestAction extends BaseModelAction {

        /** Helper to set the protected {@code model} field from the test. */
        public void setModel(Model model) {
            this.model = model;   // 'model' is a protected field in BaseModelAction
        }

        /** Expose the protected {@code validPreconditions} method. */
        public boolean publicValidPreconditions(SaxEventInterpretationContext ic,
                                                String name,
                                                Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        /** Minimal implementation required by the abstract base class. */
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                          String name,
                                          Attributes attributes) {
            // For the purpose of this test the actual model building is irrelevant.
            // Returning {@code null} is acceptable because the method is never invoked
            // by the {@code validPreconditions} logic we are testing.
            return null;
        }
    }
}
