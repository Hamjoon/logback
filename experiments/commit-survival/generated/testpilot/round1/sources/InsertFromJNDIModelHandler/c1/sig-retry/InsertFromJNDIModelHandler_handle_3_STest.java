package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext that will receive the looked‑up model.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Create a real InsertFromJNDIModel and inject the required attributes
        // via reflection – this avoids depending on the exact getter names.
        InsertFromJNDIModel insertModel = new InsertFromJNDIModel();
        String jndiName = "java:comp/env/myModel";
        String scopeString = "LOCAL";

        Field jndiField = InsertFromJNDIModel.class.getDeclaredField("jndiName");
        jndiField.setAccessible(true);
        jndiField.set(insertModel, jndiName);

        Field scopeField = InsertFromJNDIModel.class.getDeclaredField("scope");
        scopeField.setAccessible(true);
        scopeField.set(insertModel, scopeString);

        // Mock the object that JNDIUtil.lookup will return – it must be a Model.
        Model lookedUpModel = Mockito.mock(Model.class);

        // Mock the static JNDIUtil.lookup method.  The handler uses the
        // signature lookup(String, Class<T>) so we mock that exact call.
        try (MockedStatic<JNDIUtil> mockedJndi = Mockito.mockStatic(JNDIUtil.class)) {
            mockedJndi.when(() -> JNDIUtil.lookup(jndiName, Model.class))
                      .thenReturn(lookedUpModel);

            // The handler requires a Context; a mock is sufficient.
            Context context = Mockito.mock(Context.class);
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);

            // ----- act ---------------------------------------------------------
            handler.handle(mic, insertModel);

            // ----- assert ------------------------------------------------------
            // Verify that the looked‑up model was added to the MIC with the LOCAL scope.
            Mockito.verify(mic).addModel(lookedUpModel, ActionUtil.Scope.LOCAL);
        }
    }
}
