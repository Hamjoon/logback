package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SBDTest {

    @Test
    public void testValidPreconditions() throws ActionException {
        // Arrange – create mocks for the context and attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act – use the default implementation (which should return true)
        BaseModelAction<Model> defaultAction = new BaseModelAction<Model>() {
            @Override
            protected Model buildModel(SaxEventInterpretationContext intercon,
                                       String name,
                                       Attributes attributes) throws ActionException {
                // Not needed for this test
                return null;
            }
        };
        boolean defaultResult = defaultAction.validPreconditions(ctx, "someElement", attrs);

        // Assert – default implementation must return true
        assertTrue("BaseModelAction's default validPreconditions should return true", defaultResult);

        // Act – create a subclass that overrides validPreconditions to return false
        BaseModelAction<Model> overriddenAction = new BaseModelAction<Model>() {
            @Override
            protected Model buildModel(SaxEventInterpretationContext intercon,
                                       String name,
                                       Attributes attributes) throws ActionException {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                                 String name,
                                                 Attributes attributes) {
                return false;
            }
        };
        boolean overriddenResult = overriddenAction.validPreconditions(ctx, "someElement", attrs);

        // Assert – overridden implementation must return false
        assertFalse("Overridden validPreconditions should return false", overriddenResult);
    }
}
