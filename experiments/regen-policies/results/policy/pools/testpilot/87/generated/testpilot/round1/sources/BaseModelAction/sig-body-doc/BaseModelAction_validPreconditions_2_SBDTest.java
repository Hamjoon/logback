package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertTrue;

/**
 * Tests the default implementation of {@link BaseModelAction#validPreconditions(
 * SaxEventInterpretationContext, String, Attributes)}.
 */
public class BaseModelAction_validPreconditions_2_SBDTest {

    /**
     * The default {@code validPreconditions} implementation in {@code BaseModelAction}
     * simply returns {@code true}. This test verifies that behaviour.
     */
    @Test
    public void testValidPreconditions() throws ActionException {
        // Arrange: create a concrete subclass of BaseModelAction that does not
        // override validPreconditions (so the default implementation is used).
        TestAction action = new TestAction();

        // Mock the required parameters.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "someElement";

        // Act: invoke the protected method (accessible because the test class is
        // in the same package as BaseModelAction).
        boolean preconditionsOk = action.validPreconditions(ctx, elementName, attrs);

        // Assert: the default implementation must return true.
        assertTrue("BaseModelAction.validPreconditions should return true by default", preconditionsOk);
    }

    /**
     * Minimal concrete implementation of {@code BaseModelAction} required for
     * instantiation in the test. The {@code buildModel} method is not used in
     * this test, so it simply returns {@code null}.
     */
    private static class TestAction extends BaseModelAction<Model> {
        @Override
        protected Model buildModel(SaxEventInterpretationContext intercon,
                                   String name,
                                   Attributes attributes) throws ActionException {
            // Not needed for this test.
            return null;
        }
    }
}
