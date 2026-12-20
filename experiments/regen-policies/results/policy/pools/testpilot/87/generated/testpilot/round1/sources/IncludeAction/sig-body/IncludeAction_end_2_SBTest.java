package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IncludeAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // --------------------------------------------------------------------
        // Prepare the IncludeAction instance and inject the required fields.
        // --------------------------------------------------------------------
        IncludeAction action = new IncludeAction();

        // the IncludeModel that will be on the stack
        IncludeModel includeModel = new IncludeModel();

        // use reflection to set the (package‑private / protected) fields
        setField(action, "includeModel", includeModel);
        setField(action, "inError", false);

        // --------------------------------------------------------------------
        // Scenario 1 – a parent model is present.
        // --------------------------------------------------------------------
        Model parentModel = Mockito.mock(Model.class);
        setField(action, "parentModel", parentModel);

        SaxEventInterpretationContext ctxWithParent = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithParent.peekModel()).thenReturn(includeModel);

        // invoke the method under test
        action.end(ctxWithParent, "dummy");

        // verify that the parent received the sub‑model and the context popped the model
        Mockito.verify(parentModel).addSubModel(includeModel);
        Mockito.verify(ctxWithParent).popModel();

        // --------------------------------------------------------------------
        // Scenario 2 – no parent model (parentModel == null).
        // --------------------------------------------------------------------
        setField(action, "parentModel", null);

        SaxEventInterpretationContext ctxWithoutParent = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithoutParent.peekModel()).thenReturn(includeModel);

        // invoke again
        action.end(ctxWithoutParent, "dummy2");

        // with no parent, addSubModel must not be called and popModel must not be invoked
        Mockito.verify(ctxWithoutParent, Mockito.never()).popModel();
        // (no parent mock to verify – we only ensure no interaction with a previous mock)
    }

    /**
     * Helper that sets a field (even if it is private / package‑private) via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
