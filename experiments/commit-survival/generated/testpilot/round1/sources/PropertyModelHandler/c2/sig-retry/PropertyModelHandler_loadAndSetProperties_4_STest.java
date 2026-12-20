package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyModelHandler#loadAndSetProperties(ModelInterpretationContext, InputStream, Scope)}.
 */
public class PropertyModelHandler_loadAndSetProperties_4_STest {

    @Test
    public void testLoadAndSetPropertiesLocal() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a simple properties file (key=value pairs)
        // --------------------------------------------------------------------
        String props = "key1=value1\nkey2=value2";
        InputStream stream = new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // 1) Scope.LOCAL – properties must be added to the ModelInterpretationContext
        // --------------------------------------------------------------------
        Context context = new ContextBase();                     // real Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        PropertyModelHandler handler = new PropertyModelHandler(context);

        handler.loadAndSetProperties(mic, stream, Scope.LOCAL);

        // Verify that the MIC received the two properties
        assertEquals("value1", mic.getProperty("key1"));
        assertEquals("value2", mic.getProperty("key2"));

        // The Context must stay untouched for LOCAL scope
        assertNull(context.getProperty("key1"));
        assertNull(context.getProperty("key2"));
    }

    @Test
    public void testLoadAndSetPropertiesContext() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a simple properties file (key=value pairs)
        // --------------------------------------------------------------------
        String props = "key1=value1\nkey2=value2";
        InputStream stream = new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // 2) Scope.CONTEXT – properties must be stored in the Context
        // --------------------------------------------------------------------
        Context context = new ContextBase();                     // real Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        PropertyModelHandler handler = new PropertyModelHandler(context);

        handler.loadAndSetProperties(mic, stream, Scope.CONTEXT);

        // Verify that the Context received the two properties
        assertEquals("value1", context.getProperty("key1"));
        assertEquals("value2", context.getProperty("key2"));

        // The MIC should not contain the properties for CONTEXT scope
        assertNull(mic.getProperty("key1"));
        assertNull(mic.getProperty("key2"));
    }
}
