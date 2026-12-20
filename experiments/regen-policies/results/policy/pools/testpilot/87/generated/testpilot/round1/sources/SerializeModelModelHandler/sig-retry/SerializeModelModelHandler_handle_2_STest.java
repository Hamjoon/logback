package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link SerializeModelModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SerializeModelModelHandler_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // ---------- Successful serialization ----------
        // create a temporary file that will receive the serialized model
        Path tempFile = Files.createTempFile("logback-model", ".ser");
        tempFile.toFile().deleteOnExit();

        // a minimal, serializable Model implementation used as the root model
        class SimpleModel extends Model implements Serializable {
            private static final long serialVersionUID = 1L;
            final String payload;
            SimpleModel(String payload) { this.payload = payload; }
        }
        SimpleModel rootModel = new SimpleModel("test-payload");

        // create a real ModelInterpretationContext and set the root model
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.setModel(rootModel);

        // configure the SerializeModelModel with the temporary file path
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.toString());

        // invoke the handler (it requires a Context in its constructor)
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        handler.handle(mic, serializeModel);

        // read the file back and verify the serialized content matches the original model
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tempFile.toFile()))) {
            Object deserialized = ois.readObject();
            assertTrue("Deserialized object should be a SimpleModel", deserialized instanceof SimpleModel);
            SimpleModel sm = (SimpleModel) deserialized;
            assertEquals("Payload must survive the round‑trip", rootModel.payload, sm.payload);
        }

        // ---------- Error handling when the required 'file' attribute is missing ----------
        SerializeModelModel missingFileModel = new SerializeModelModel(); // no file attribute set
        try {
            handler.handle(mic, missingFileModel);
            fail("Expected ModelHandlerException because the 'file' attribute is missing");
        } catch (ModelHandlerException e) {
            // the exception message should mention the missing file attribute
            assertThat(e.getMessage(), Matchers.containsString("file"));
        }
    }
}
