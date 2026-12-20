package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests for {@link PropertyModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // ---------- test LOCAL scope ----------
        ModelInterpretationContext micLocal = Mockito.mock(ModelInterpretationContext.class);
        PropertyModel localModel = new PropertyModel();
        localModel.setName("localKey");
        localModel.setValue("localValue");
        localModel.setScope(ActionUtil.Scope.LOCAL);

        new PropertyModelHandler().handle(micLocal, localModel);

        // verify that the property is added as a local property
        Mockito.verify(micLocal, times(1)).addLocalProperty("localKey", "localValue");
        // ensure that the generic addProperty method is NOT called for LOCAL scope
        Mockito.verify(micLocal, Mockito.never()).addProperty(Mockito.anyString(), Mockito.anyString());

        // ---------- test CONTEXT (default) scope ----------
        ModelInterpretationContext micContext = Mockito.mock(ModelInterpretationContext.class);
        PropertyModel contextModel = new PropertyModel();
        contextModel.setName("ctxKey");
        contextModel.setValue("ctxValue");
        contextModel.setScope(ActionUtil.Scope.CONTEXT);

        new PropertyModelHandler().handle(micContext, contextModel);

        // verify that the property is added to the context (global) scope
        Mockito.verify(micContext, times(1)).addProperty("ctxKey", "ctxValue");
        // ensure that the local‑property method is NOT called for CONTEXT scope
        Mockito.verify(micContext, Mockito.never()).addLocalProperty(Mockito.anyString(), Mockito.anyString());
    }
}
