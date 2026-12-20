package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;

/**
 * Unit test for {@link BaseModelAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The test verifies that {@code begin} creates a {@link Model} instance via {@code buildModel()}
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

        // Create a mock Model that will be returned by the overridden buildModel().
        Model expectedModel = Mockito.mock(Model.class);

        // Create a concrete instance of BaseModelAction that returns the mock Model.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildModel() {
                return expectedModel;
            }
        };

        // ----- act -----------------------------------------------------------
        action.begin(context, "test-element", attributes);

        // ----- assert --------------------------------------------------------
        // Capture the argument passed to context.pushObject(...).
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context).pushObject(captor.capture());

        Object actualPushed = captor.getValue();

        // The object pushed onto the context must be exactly the Model instance
        // returned by buildModel().
        assertSame("BaseModelAction#begin should push the Model created by buildModel()",
                expectedModel, actualPushed);
    }
}
