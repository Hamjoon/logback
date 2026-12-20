package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the Logback Context
        Context context = mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(context);

        // Mock the InsertFromJNDIModel with the required attributes
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        String jndiName = "java:comp/env/myJndi";
        String propertyName = "myProp";
        when(model.getName()).thenReturn(jndiName);
        when(model.getProperty()).thenReturn(propertyName);
        // Use CONTEXT scope – this is the most common case
        when(model.getScope()).thenReturn(ActionUtil.Scope.CONTEXT);

        // Mock static JNDI lookup to return a deterministic value
        String jndiValue = "jndiLookupResult";
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class)) {
            jndiMock.when(() -> JNDIUtil.lookup(jndiName)).thenReturn(jndiValue);

            // ----- act ---------------------------------------------------------
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();
            handler.handle(mic, model);

            // ----- assert ------------------------------------------------------
            // Verify that the value obtained from JNDI was stored in the context
            verify(context, times(1)).putProperty(propertyName, jndiValue);
        }
    }
}
