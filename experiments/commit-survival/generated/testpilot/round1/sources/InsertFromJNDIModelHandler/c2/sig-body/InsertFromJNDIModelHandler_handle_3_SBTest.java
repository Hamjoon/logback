package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // mic.subst should return the argument unchanged
        Mockito.when(mic.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the InsertFromJNDIModel
        InsertFromJNDIModel model = Mockito.mock(InsertFromJNDIModel.class);
        String envEntryName = "java:comp/env/myEntry";
        String asKey = "myVar";
        String scopeStr = "local";

        Mockito.when(model.getEnvEntryName()).thenReturn(envEntryName);
        Mockito.when(model.getAs()).thenReturn(asKey);
        Mockito.when(model.getScopeStr()).thenReturn(scopeStr);

        // Mock JNDI static utilities
        Context mockCtx = Mockito.mock(Context.class);
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class)) {
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockCtx);
            jndiMock.when(() -> JNDIUtil.lookupString(mockCtx, envEntryName))
                    .thenReturn("jndiValue");

            // Mock ModelUtil static method to verify it is called correctly
            try (MockedStatic<ModelUtil> modelUtilMock = Mockito.mockStatic(ModelUtil.class)) {

                // ----- act -------------------------------------------------------
                InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();
                handler.handle(mic, model);

                // ----- assert ----------------------------------------------------
                // Verify that ModelUtil.setProperty was invoked with the expected arguments
                modelUtilMock.verify(() ->
                        ModelUtil.setProperty(
                                Mockito.eq(mic),
                                Mockito.eq(asKey),
                                Mockito.eq("jndiValue"),
                                Mockito.eq(Scope.LOCAL)
                        ), Mockito.times(1));
            }
        }
    }
}
