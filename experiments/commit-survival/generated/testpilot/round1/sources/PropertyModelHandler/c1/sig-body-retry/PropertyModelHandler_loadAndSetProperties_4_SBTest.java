package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyModelHandler_loadAndSetProperties_4_SBTest {

    /**
     * A minimal {@link ModelInterpretationContext} that records the properties
     * added via {@code addModelProperty}. The real Logback implementation adds
     * the property to the underlying model; for the purpose of this unit test
     * we only need to verify that the correct key/value pairs are passed to
     * {@code ModelUtil.setProperties} (which internally calls
     * {@code ModelInterpretationContext.addModelProperty}).
     */
    private static class RecordingModelInterpretationContext extends ModelInterpretationContext {
        private final Map<String, String> recorded = new HashMap<>();
        private ActionUtil.Scope recordedScope = null;

        public RecordingModelInterpretationContext(Context context) {
            super(context);
        }

        @Override
        public void addModelProperty(String key, String value, ActionUtil.Scope scope) {
            recorded.put(key, value);
            recordedScope = scope;
        }

        Map<String, String> getRecorded() {
            return recorded;
        }

        ActionUtil.Scope getRecordedScope() {
            return recordedScope;
        }
    }

    @Test
    public void testLoadAndSetProperties() throws IOException {
        // Prepare a simple properties file in memory.
        String propsContent = "alpha=one\nbeta=two\n";
        ByteArrayInputStream istream = new ByteArrayInputStream(propsContent.getBytes());

        // Set up the context and the custom ModelInterpretationContext that records calls.
        Context context = new ContextBase();
        RecordingModelInterpretationContext mic = new RecordingModelInterpretationContext(context);

        // Invoke the method under test.
        PropertyModelHandler handler = new PropertyModelHandler(context);
        handler.loadAndSetProperties(mic, istream, ActionUtil.Scope.LOCAL);

        // Verify that all properties have been recorded with the correct values.
        Map<String, String> recorded = mic.getRecorded();
        assertEquals("Expected exactly two properties to be loaded", 2, recorded.size());
        assertEquals("one", recorded.get("alpha"));
        assertEquals("two", recorded.get("beta"));

        // Verify that the scope used is the one we passed in.
        assertEquals(ActionUtil.Scope.LOCAL, mic.getRecordedScope());
    }
}
