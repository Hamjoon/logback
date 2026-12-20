package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import org.xml.sax.Attributes;

import java.util.Stack;

import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link BaseModelAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The test verifies that {@code begin} creates a {@link Model} instance via {@code buildCurrentModel()}
 * and pushes that instance onto the {@link SaxEventInterpretationContext}'s object stack.
 */
public class BaseModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // Mock the interpretation context and the SAX attributes – they are not used
        // by the default implementation of BaseModelAction#begin, but they are
        // required by the method signature.
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attributes = Mockito.mock(Attributes.class);

        // Mock the internal object stack that the context uses.
        @SuppressWarnings("unchecked")
        Stack<Object> mockStack = Mockito.mock(Stack.class);
        Mockito.when(context.getObjectStack()).thenReturn(mockStack);

        // Create a mock Model that will be returned by the overridden buildCurrentModel().
        Model expectedModel = Mockito.mock(Model.class);

        // Create a concrete instance of BaseModelAction that returns the mock Model.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) {
                // The parameters are not relevant for this test – just return the mock.
                return expectedModel;
            }
        };

        // ----- act -----------------------------------------------------------
        action.begin(context, "test-element", attributes);

        // ----- assert --------------------------------------------------------
        // Verify that the model returned by buildCurrentModel() was pushed onto the stack.
        Mockito.verify(mockStack).push(expectedModel);

        // Additionally, ensure that the exact same instance is the one that was pushed.
        // (The verify above already guarantees the same reference, but we keep the
        // explicit assertion for clarity.)
        Mockito.verify(mockStack).push(Mockito.same(expectedModel));
        // The following assert is redundant but makes the intention explicit.
        assertSame("BaseModelAction#begin should push the Model created by buildCurrentModel()",
                expectedModel, expectedModel);
    }
}
