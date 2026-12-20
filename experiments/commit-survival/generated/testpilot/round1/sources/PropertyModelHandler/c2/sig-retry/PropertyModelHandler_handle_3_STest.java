package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests for {@link PropertyModelHandler#handle(InterpretationContext, PropertyModel)}.
 */
public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // ---------- test LOCAL scope ----------
        InterpretationContext icLocal = Mockito.mock(InterpretationContext.class);
        PropertyModel localModel = new PropertyModel();
        localModel.setName("localKey");
        localModel.setValue("localValue");
        // PropertyModel stores the scope as a String, so we use the enum name
        localModel.setScope(ActionUtil.Scope.LOCAL.name());

        // PropertyModelHandler requires a Context instance in its constructor
        Context mockContext = Mockito.mock(Context.class);
        new PropertyModelHandler(mockContext).handle(icLocal, localModel);

        // verify that the property is added as a local property
        Mockito.verify(icLocal, times(1)).addLocalProperty("localKey", "localValue");
        // ensure that the generic addProperty method is NOT called for LOCAL scope
        Mockito.verify(icLocal, Mockito.never()).addProperty(Mockito.anyString(), Mockito.anyString());

        // ---------- test CONTEXT (default) scope ----------
        InterpretationContext icContext = Mockito.mock(InterpretationContext.class);
        PropertyModel contextModel = new PropertyModel();
        contextModel.setName("ctxKey");
        contextModel.setValue("ctxValue");
        // set scope to CONTEXT (global) using the enum name
        contextModel.setScope(ActionUtil.Scope.CONTEXT.name());

        new PropertyModelHandler(mockContext).handle(icContext, contextModel);

        // verify that the property is added to the context (global) scope
        Mockito.verify(icContext, times(1)).addProperty("ctxKey", "ctxValue");
        // ensure that the local‑property method is NOT called for CONTEXT scope
        Mockito.verify(icContext, Mockito.never()).addLocalProperty(Mockito.anyString(), Mockito.anyString());
    }
}
