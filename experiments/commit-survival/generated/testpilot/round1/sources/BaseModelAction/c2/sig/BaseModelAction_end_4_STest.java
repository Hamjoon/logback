package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link BaseModelAction#end(SaxEventInterpretationContext, String)} method.
 */
public class BaseModelAction_end_4_STest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // child model that the action is supposed to add to its parent
        Model childModel = mock(Model.class);

        // parent model that should receive the child via add(...)
        Model parentModel = mock(Model.class);

        // mock interpretation context that returns the parent model
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        when(ctx.getModel()).thenReturn(parentModel);

        // concrete instance of BaseModelAction – we only need a stub for begin()
        BaseModelAction action = new BaseModelAction() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                    throws ActionException {
                // No‑op for this test
            }

            {
                // inject the child model directly (the protected field)
                this.model = childModel;
            }
        };

        // ----- act -----------------------------------------------------------
        action.end(ctx, "anyElementName");

        // ----- assert --------------------------------------------------------
        // verify that the parent model's add method was called with the child model
        verify(parentModel, times(1)).add(childModel);
        // ensure no other interactions with the parent model
        verifyNoMoreInteractions(parentModel);
    }
}
