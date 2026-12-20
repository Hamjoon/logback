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
        actionWithModel.setModel(mockModel); // BaseModelAction provides a setter for the protected field
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        boolean resultWhenModelPresent = actionWithModel.publicValidPreconditions(mockContext, "someElement", mockAttributes);
        assertTrue("validPreconditions should return true when a model is set", resultWhenModelPresent);

        // ----- scenario 2: model is absent -> should return false -----
        TestAction actionWithoutModel = new TestAction(); // no model set
        boolean resultWhenModelAbsent = actionWithoutModel.publicValidPreconditions(mockContext, "someElement", mockAttributes);
        assertFalse("validPreconditions should return false when no model is set", resultWhenModelAbsent);
    }

    /**
     * Concrete subclass that simply exposes the protected {@code validPreconditions}
     * method for testing purposes.
     */
    private static class TestAction extends BaseModelAction {
        public boolean publicValidPreconditions(SaxEventInterpretationContext ic,
                                                String name,
                                                Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }
}
