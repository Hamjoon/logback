package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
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

        // mock interpretation context that returns the parent model when peeked
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        when(ctx.peekObject()).thenReturn(parentModel);
        // end() will call popObject(); we don't care about its behaviour
        doNothing().when(ctx).popObject();

        // concrete instance of BaseModelAction – we only need to supply a stub for
        // buildCurrentModel() and make sure the protected field `model` is set.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                              String name,
                                              Attributes attributes) {
                // the model that end() will try to add to the parent
                return childModel;
            }

            @Override
            public void begin(SaxEventInterpretationContext ic,
                              String name,
                              Attributes attributes) throws ActionException {
                // initialise the protected `model` field without invoking the real logic
                this.model = childModel;
                // we do not need to push anything onto the context stack for this test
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
