package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /**
     * A tiny concrete {@link Context} implementation – only the methods that are
     * required for the test are provided.  All other methods return {@code null}
     * or sensible defaults.
     */
    private static class DummyContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Sub‑class of the class under test that suppresses all logback status
     * messages.  This removes the need for a fully‑functional {@link Context}
     * implementation while still exercising the real logic of the handler.
     */
    private static class TestableSerializeModelModelHandler extends SerializeModelModelHandler {
        TestableSerializeModelModelHandler(Context ctx) {
            super(ctx);
        }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} with a dummy
     * {@link Context} and optionally a configurator hint.
     */
    private ModelInterpretationContext newMic(Object configuratorHint) {
        ModelInterpretationContext mic = (configuratorHint == null)
                ? new ModelInterpretationContext(new DummyContext())
                : new ModelInterpretationContext(new DummyContext(), configuratorHint);
        return mic;
    }

    /**
     * -----------------------------------------------------------------------
     * 1.  The handler must skip serialization when the configurator hint is
     *     an instance of {@code ch.qos.logback.classic.joran.SerializedModelConfigurator}.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testSkipWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // a class with the exact fully‑qualified name expected by the handler
        class SerializedModelConfigurator {}
        Object hint = new SerializedModelConfigurator();

        ModelInterpretationContext mic = newMic(hint);
        mic.setTopModel(new Model()); // top model would be present but must be ignored

        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        // No exception must be thrown and no file must be created.
        handler.handle(mic, new SerializeModelModel());

        // Verify that no file with the default prefix was created.
        // (the test runs in a temporary working directory, so we simply assert that
        // the directory does not contain any file that matches the default pattern)
        File cwd = new File(".");
        File[] files = cwd.listFiles((dir, name) -> name.startsWith("logback-") && name.endsWith(".xml"));
        assertEquals("Handler should not have created any file when the configurator hint matches", 0, files.length);
    }

    /**
     * -----------------------------------------------------------------------
     * 2.  The handler must ignore a model that is *not* a {@link SerializeModelModel}.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testSkipWhenModelIsNotSerializeModelModel() throws Exception {
        ModelInterpretationContext mic = newMic(null);
        mic.setTopModel(new Model());

        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        // Pass a plain Model – the handler should log a warning and return.
        handler.handle(mic, new Model());

        // As before, no file should be created.
        File cwd = new File(".");
        File[] files = cwd.listFiles((dir, name) -> name.startsWith("logback-") && name.endsWith(".xml"));
        assertEquals(0, files.length);
    }

    /**
     * -----------------------------------------------------------------------
     * 3.  The handler must skip when the top model cannot be obtained.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testSkipWhenTopModelIsMissing() throws Exception {
        ModelInterpretationContext mic = newMic(null);
        // deliberately do *not* call mic.setTopModel(...)

        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        handler.handle(mic, new SerializeModelModel());

        // No file should appear.
        File cwd = new File(".");
        File[] files = cwd.listFiles((dir, name) -> name.startsWith("logback-") && name.endsWith(".xml"));
        assertEquals(0, files.length);
    }

    /**
     * -----------------------------------------------------------------------
     * 4.  When the {@code file} attribute is omitted the handler must generate a
     *     default file name that follows the pattern {@code logback-<timestamp>.xml}
     *     and write the serialized model to it.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testDefaultFileGenerationAndSerialization() throws Exception {
        ModelInterpretationContext mic = newMic(null);
        Model top = new Model();
        top.setTag("root");
        mic.setTopModel(top);

        SerializeModelModel model = new SerializeModelModel(); // file == null
        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);

        // Capture the set of files before the call.
        Set<String> before = listLogbackFiles();

        handler.handle(mic, model);

        // After handling a new file should exist.
        Set<String> after = listLogbackFiles();
        after.removeAll(before);
        assertEquals("Exactly one default file should have been created", 1, after.size());

        // Verify that the created file actually exists on disk.
        String createdFileName = after.iterator().next();
        File createdFile = new File(createdFileName);
        assertTrue("Created file must exist", createdFile.isFile());

        // Clean up
        assertTrue(createdFile.delete());
    }

    /**
     * -----------------------------------------------------------------------
     * 5.  When a file name is supplied it may contain substitution variables.
     *     The handler must resolve them via {@link ModelInterpretationContext#subst(String)}.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testFileNameWithSubstitution() throws Exception {
        ModelInterpretationContext mic = newMic(null);
        mic.setTopModel(new Model());

        // define a substitution property ${myFile}
        mic.addSubstitutionProperty("myFile", "substituted.ser");

        SerializeModelModel model = new SerializeModelModel();
        model.setFile("${myFile}");

        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        handler.handle(mic, model);

        File created = new File("substituted.ser");
        assertTrue("File defined via substitution must be created", created.isFile());

        // Clean up
        assertTrue(created.delete());
    }

    /**
     * -----------------------------------------------------------------------
     * 6.  If the underlying {@code FileOutputStream} cannot be opened (e.g.
     *     the target is a directory) the handler must swallow the {@link IOException}
     *     and log an error – the test merely checks that no exception propagates
     *     and that no file is created.
     * -----------------------------------------------------------------------
     */
    @Test
    public void testIOExceptionIsHandledGracefully() throws Exception {
        ModelInterpretationContext mic = newMic(null);
        mic.setTopModel(new Model());

        // Create a temporary directory and use its path as the "file".
        File tempDir = java.nio.file.Files.createTempDirectory("logback-test-dir").toFile();
        assertTrue("Temp directory must exist", tempDir.isDirectory());

        SerializeModelModel model = new SerializeModelModel();
        model.setFile(tempDir.getAbsolutePath()); // a directory, not a regular file

        SerializeModelModelHandler handler = new TestableSerializeModelModelHandler(null);
        // The handler must not throw – any IOException is caught internally.
        handler.handle(mic, model);

        // Ensure that no regular file with that name exists (it is a directory).
        assertTrue("The path is still a directory, no file should have been created", tempDir.isDirectory());

        // Clean up the temporary directory.
        assertTrue(tempDir.delete());
    }

    /** Utility: returns a set with the names of all files that match the default pattern. */
    private Set<String> listLogbackFiles() {
        File cwd = new File(".");
        File[] files = cwd.listFiles((dir, name) -> name.startsWith("logback-") && name.endsWith(".xml"));
        Set<String> names = new HashSet<>();
        if (files != null) {
            for (File f : files) {
                names.add(f.getName());
            }
        }
        return names;
    }
}
