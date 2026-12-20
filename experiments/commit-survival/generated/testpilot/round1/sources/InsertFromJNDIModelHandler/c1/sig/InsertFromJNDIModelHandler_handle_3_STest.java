package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link InsertFromJNDIModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext that will receive the looked‑up model.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock the InsertFromJNDIModel that supplies the JNDI name and the scope.
        InsertFromJNDIModel insertModel = Mockito.mock(InsertFromJNDIModel.class);
        String jndiName = "java:comp/env/myModel";
        String scopeString = "LOCAL"; // matches ActionUtil.Scope enum constant
        Mockito.when(insertModel.getJndiName()).thenReturn(jndiName);
        Mockito.when(insertModel.getScope()).thenReturn(scopeString);

        // Mock the object that JNDIUtil.lookup will return – it must be a Model.
        Model lookedUpModel = Mockito.mock(Model.class);

        // Mock the static JNDIUtil.lookup method.
        try (var mockedJndi = Mockito.mockStatic(JNDIUtil.class)) {
            mockedJndi.when(() -> JNDIUtil.lookup(jndiName)).thenReturn(lookedUpModel);

            // The handler under test.
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();

            // ----- act ---------------------------------------------------------
            handler.handle(mic, insertModel);

            // ----- assert ------------------------------------------------------
            // Verify that the looked‑up model was added to the MIC with the correct scope.
            Mockito.verify(mic).addModel(lookedUpModel, ActionUtil.Scope.LOCAL);
        }
    }
}
