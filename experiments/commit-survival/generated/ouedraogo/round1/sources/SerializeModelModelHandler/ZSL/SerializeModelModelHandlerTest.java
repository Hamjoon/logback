package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /**
     * A test‑specific subclass that records the arguments passed to {@code writeModel}
     * instead of performing real file I/O.
     */
    private static class TestableSerializeModelModelHandler extends SerializeModelModelHandler {
        String capturedFile;
        Model capturedModel;
        boolean writeInvoked = false;

        TestableSerializeModelModelHandler(Context context) {
            super(context);
        }

        @Override
        // package‑private visibility in the class under test, so we can override it here
        void writeModel(String fileStr, Model firstModel) {
            this.capturedFile = fileStr;
            this.capturedModel = firstModel;
            this.writeInvoked = true;
        }
    }

    /**
     * Helper method to create a {@link ModelInterpretationContext} with a non‑null
     * top model (required for the successful serialization path).
     */
    private ModelInterpretationContext createMicWithTopModel() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.setTopModel(new Model()); // the model that will be “serialized”
        return mic;
    }

    /**
     * Test that the handler skips serialization when the configurator hint is an
     * instance of {@code ch.qos.logback.classic.joran.SerializedModelConfigurator}.
     */
    @Test
    public void testSkipWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // create a dummy configurator whose fully‑qualified name matches the check
        ch.qos.logback.classic.joran.SerializedModelConfigurator hint =
                new ch.qos.logback.classic.joran.SerializedModelConfigurator();

        ModelInterpretationContext mic = new ModelInterpretationContext(null, hint);
        // top model is irrelevant because the method should return before it is accessed
        mic.setTopModel(new Model());

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        SerializeModelModel model = new SerializeModelModel(); // file is null – irrelevant here

        handler.handle(mic, model);

        // No write should have happened
        assertFalse("writeModel must not be invoked when configurator hint matches", handler.writeInvoked);
    }

    /**
     * Test that the handler warns and does nothing when the supplied model is not an
     * instance of {@link SerializeModelModel}.
     */
    @Test
    public void testNonSerializeModelModelIsIgnored() throws Exception {
        ModelInterpretationContext mic = createMicWithTopModel();

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        Model wrongModel = new Model(); // plain Model, not SerializeModelModel

        handler.handle(mic, wrongModel);

        assertFalse("writeModel must not be invoked for a non‑SerializeModelModel", handler.writeInvoked);
    }

    /**
     * Test that the handler warns and does nothing when the top model cannot be found.
     */
    @Test
    public void testMissingTopModelIsHandledGracefully() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // deliberately do NOT set a top model

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        SerializeModelModel model = new SerializeModelModel(); // file is null

        handler.handle(mic, model);

        assertFalse("writeModel must not be invoked when top model is missing", handler.writeInvoked);
    }

    /**
     * Test the default‑file‑generation path (no explicit file attribute).
     * The generated file name must follow the pattern defined by {@link CoreConstants#FILE_TIMESTAMP_PATTERN}
     * and must end with {@link CoreConstants#MODEL_CONFIG_FILE_EXTENSION}.
     */
    @Test
    public void testDefaultFileGeneration() throws Exception {
        ModelInterpretationContext mic = createMicWithTopModel();

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        SerializeModelModel model = new SerializeModelModel(); // file attribute left null

        handler.handle(mic, model);

        assertTrue("writeModel should have been invoked", handler.writeInvoked);
        assertNotNull("captured file name must not be null", handler.capturedFile);
        assertSame("captured model must be the top model", mic.getTopModel(), handler.capturedModel);

        String expectedStart = "logback-";
        String expectedEnd = CoreConstants.MODEL_CONFIG_FILE_EXTENSION;
        assertTrue("File name should start with the default prefix",
                handler.capturedFile.startsWith(expectedStart));
        assertTrue("File name should end with the model config extension",
                handler.capturedFile.endsWith(expectedEnd));
    }

    /**
     * Test that an explicit file name containing a substitution variable is correctly
     * resolved via {@link ModelInterpretationContext#subst(String)}.
     */
    @Test
    public void testExplicitFileWithSubstitution() throws Exception {
        ModelInterpretationContext mic = createMicWithTopModel();
        mic.addSubstitutionProperty("logFile", "myLogbackConfig.xml");

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("${logFile}"); // use a variable that must be substituted

        handler.handle(mic, model);

        assertTrue("writeModel should have been invoked", handler.writeInvoked);
        assertEquals("Substituted file name must be used", "myLogbackConfig.xml", handler.capturedFile);
        assertSame("Captured model must be the top model", mic.getTopModel(), handler.capturedModel);
    }

    /**
     * Test that when a concrete (non‑null) file name without substitution is supplied,
     * it is used verbatim.
     */
    @Test
    public void testExplicitFileWithoutSubstitution() throws Exception {
        ModelInterpretationContext mic = createMicWithTopModel();

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("staticFileName.xml");

        handler.handle(mic, model);

        assertTrue("writeModel should have been invoked", handler.writeInvoked);
        assertEquals("Provided file name must be used unchanged", "staticFileName.xml", handler.capturedFile);
    }
}

/**
 * Minimal stub class whose fully‑qualified name matches the one that the handler
 * checks for. Placed in the correct package so that {@code getClass().getName()}
 * returns {@code "ch.qos.logback.classic.joran.SerializedModelConfigurator"}.
 */
package ch.qos.logback.classic.joran;

public class SerializedModelConfigurator {
    // No implementation required – the handler only inspects the class name.
}
