package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModelHandler#loadAndSetProperties(ModelInterpretationContext, InputStream, Scope)}.
 */
public class PropertyModelHandler_loadAndSetProperties_4_STest {

    @Test
    public void testLoadAndSetProperties() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a simple properties file (key=value pairs)
        // --------------------------------------------------------------------
        String props = "key1=value1\nkey2=value2";
        InputStream localStream = new ByteArrayInputStream(props.getBytes("UTF-8"));
        InputStream contextStream = new ByteArrayInputStream(props.getBytes("UTF-8"));

        // --------------------------------------------------------------------
        // 1) Scope.LOCAL  – properties must be added to the ModelInterpretationContext
        // --------------------------------------------------------------------
        ModelInterpretationContext micLocal = Mockito.mock(ModelInterpretationContext.class);
        Context ctxLocal = Mockito.mock(Context.class);
        Mockito.when(micLocal.getContext()).thenReturn(ctxLocal);

        PropertyModelHandler handler = new PropertyModelHandler();
        handler.loadAndSetProperties(micLocal, localStream, Scope.LOCAL);

        // Verify that the MIC received the two properties
        Mockito.verify(micLocal).addProperty("key1", "value1");
        Mockito.verify(micLocal).addProperty("key2", "value2");
        // No interaction with the Context when the scope is LOCAL
        Mockito.verifyZeroInteractions(ctxLocal);
        Mockito.verifyNoMoreInteractions(micLocal);

        // --------------------------------------------------------------------
        // 2) Scope.CONTEXT – properties must be stored in the Context
        // --------------------------------------------------------------------
        ModelInterpretationContext micContext = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(micContext.getContext()).thenReturn(ctx);

        handler.loadAndSetProperties(micContext, contextStream, Scope.CONTEXT);

        // Verify that the Context received the two properties
        Mockito.verify(ctx).putProperty("key1", "value1");
        Mockito.verify(ctx).putProperty("key2", "value2");
        // The MIC should not be used for the CONTEXT scope
        Mockito.verifyZeroInteractions(micContext);
        Mockito.verifyNoMoreInteractions(ctx);
    }
}
