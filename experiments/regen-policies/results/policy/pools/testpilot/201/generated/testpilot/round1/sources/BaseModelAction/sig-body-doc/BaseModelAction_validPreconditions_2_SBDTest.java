package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SBDTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – create mocks for the parameters required by the method
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // --------------------------------------------------------------------
        // 1. Verify the default implementation (in BaseModelAction) returns true
        // --------------------------------------------------------------------
        BaseModelAction<Model> defaultAction = new BaseModelAction<Model>() {
            @Override
            protected Model buildModel() {
                // Not used in this test
                return null;
            }

            // expose the protected method for testing
            public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                                   String name,
                                                   Attributes at) {
                return super.validPreconditions(ic, name, at);
            }
        };

        assertTrue("BaseModelAction's default validPreconditions should return true",
                defaultAction.callValidPreconditions(ctx, "someElement", attrs));

        // --------------------------------------------------------------------
        // 2. Verify that a subclass overriding the method can change the result
        // --------------------------------------------------------------------
        BaseModelAction<Model> overriddenAction = new BaseModelAction<Model>() {
            @Override
            protected Model buildModel() {
                return null;
            }

            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext ic,
                                                  String name,
                                                  Attributes at) {
                // custom logic – for the purpose of the test we simply return false
                return false;
            }

            // expose the protected method for testing
            public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                                   String name,
                                                   Attributes at) {
                return super.validPreconditions(ic, name, at);
            }
        };

        assertFalse("Overridden validPreconditions should return false",
                overriddenAction.callValidPreconditions(ctx, "someElement", attrs));
    }
}
