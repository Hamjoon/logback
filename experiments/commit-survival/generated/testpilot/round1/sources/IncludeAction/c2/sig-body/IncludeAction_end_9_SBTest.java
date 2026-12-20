package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link IncludeAction#end(SaxEventInterpretationContext, String)} method.
 */
public class IncludeAction_end_9_SBTest {

    @Test
    public void testEnd() throws ActionException {
        // -----------------------------------------------------------------
        // Scenario 1: parentModel is present – expect addSubModel and popModel
        // -----------------------------------------------------------------
        IncludeAction actionWithParent = new IncludeAction();

        IncludeModel includeModel = new IncludeModel();               // model that was pushed
        Model parentModel = Mockito.mock(Model.class);                // parent to receive sub‑model

        // inject the internal state (fields are protected, same package)
        actionWithParent.includeModel = includeModel;
        actionWithParent.parentModel = parentModel;
        actionWithParent.inError = false;

        // mock the interpretation context – it should return the includeModel on peek
        SaxEventInterpretationContext ctxWithParent = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithParent.peekModel()).thenReturn(includeModel);

        // invoke the method under test
        actionWithParent.end(ctxWithParent, "dummy");

        // verify that the parent received the sub‑model and that the context popped the model
        Mockito.verify(parentModel, Mockito.times(1)).addSubModel(includeModel);
        Mockito.verify(ctxWithParent, Mockito.times(1)).popModel();

        // -----------------------------------------------------------------
        // Scenario 2: no parentModel – expect *no* popModel and no addSubModel
        // -----------------------------------------------------------------
        IncludeAction actionWithoutParent = new IncludeAction();

        IncludeModel includeModel2 = new IncludeModel();

        actionWithoutParent.includeModel = includeModel2;
        actionWithoutParent.parentModel = null;          // explicit null parent
        actionWithoutParent.inError = false;

        SaxEventInterpretationContext ctxWithoutParent = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithoutParent.peekModel()).thenReturn(includeModel2);

        // invoke the method under test
        actionWithoutParent.end(ctxWithoutParent, "dummy");

        // verify that popModel was never called (because there is no parent)
        Mockito.verify(ctxWithoutParent, Mockito.never()).popModel();

        // there is no parent to verify addSubModel on, but we can be sure no interaction
        // with any mock parent happened – the previous mock is unrelated to this call.
    }
}
