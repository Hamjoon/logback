package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // create a model with a JNDI name and CONTEXT scope
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        String jndiName = "java:comp/env/myObject";
        // the concrete InsertFromJNDIModel uses the property name “jndiName”
        model.setJndiName(jndiName);
        // the scope property expects a Scope enum value
        model.setScope(Scope.CONTEXT);

        // mock static JNDI lookup to return a dummy object
        Object lookedUpObject = new Object();
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class)) {
            jndiMock.when(() -> JNDIUtil.lookup(jndiName)).thenReturn(lookedUpObject);

            // ----- act ---------------------------------------------------------
            // the handler requires a Context instance in its constructor
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);
            handler.handle(mic, model);

            // ----- assert ------------------------------------------------------
            // verify that the object was stored in the Context under the JNDI name
            Mockito.verify(context).putObject(jndiName, lookedUpObject);
        }
    }
}
