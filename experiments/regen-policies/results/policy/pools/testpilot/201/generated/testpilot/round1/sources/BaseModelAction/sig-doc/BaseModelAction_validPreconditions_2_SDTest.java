package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SDTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – create mocks for the parameters required by the method
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "sampleElement";

        // ---- 1. Default implementation (should return true) -----------------
        BaseModelAction<Model> defaultAction = new BaseModelAction<Model>() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op for this test
            }
        };

        boolean defaultResult = defaultAction.validPreconditions(ctx, elementName, attrs);
        assertTrue("BaseModelAction's default validPreconditions should return true", defaultResult);

        // ---- 2. Overridden implementation (should return false) -------------
        BaseModelAction<Model> overriddenAction = new BaseModelAction<Model>() {
            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon, String n, Attributes a) {
                // custom logic for the subclass – deliberately return false
                return false;
            }

            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op for this test
            }
        };

        boolean overriddenResult = overriddenAction.validPreconditions(ctx, elementName, attrs);
        assertFalse("Overridden validPreconditions should return false", overriddenResult);
    }
}
