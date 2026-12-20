package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /**
     * Helper to create a fresh ContextBase with a clean StatusManager.
     */
    private ContextBase newContext() {
        ContextBase ctx = new ContextBase();
        ctx.setName("test-context");
        return ctx;
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        Context ctx = newContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = (ImportModelHandler) ImportModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ImportModelHandler);
    }

    @Test
    public void testExtractStem_NullInput() {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNull(handler.extractStem(null));
    }

    @Test
    public void testExtractStem_NoDot() {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNull(handler.extractStem("NoDotClassName"));
    }

    @Test
    public void testExtractStem_DotAtEnd() {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStem_Valid() {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
        assertEquals("C", handler.extractStem("A.B.C"));
    }

    @Test
    public void testHandle_NullOrEmptyClassName_ShouldWarnAndNotImport() throws Exception {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel model = new ImportModel();

        // Case 1: null class name
        model.setClassName(null);
        handler.handle(mic, model);
        assertTrue(hasWarnContaining(ctx.getStatusManager(), "Empty className not allowed"));
        assertTrue(mic.getImportMapCopy().isEmpty());

        // Case 2: empty string
        model.setClassName("");
        handler.handle(mic, model);
        assertTrue(hasWarnContaining(ctx.getStatusManager(), "Empty className not allowed"));
        assertTrue(mic.getImportMapCopy().isEmpty());

        // Case 3: all spaces
        model.setClassName("   ");
        handler.handle(mic, model);
        assertTrue(hasWarnContaining(ctx.getStatusManager(), "Empty className not allowed"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_IncorrectFormat_NoDot_ShouldWarnAndNotImport() throws Exception {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel model = new ImportModel();

        model.setClassName("NoDotClass");
        handler.handle(mic, model);
        assertTrue(hasWarnContaining(ctx.getStatusManager(),
                "[NoDotClass] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_IncorrectFormat_DotAtEnd_ShouldWarnAndNotImport() throws Exception {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel model = new ImportModel();

        model.setClassName("com.example.");
        handler.handle(mic, model);
        assertTrue(hasWarnContaining(ctx.getStatusManager(),
                "[com.example.] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_ValidClassName_ShouldAddImport() throws Exception {
        Context ctx = newContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel model = new ImportModel();

        String fqcn = "org.example.MyAppender";
        String expectedStem = "MyAppender";

        model.setClassName(fqcn);
        handler.handle(mic, model);

        // No warning should be added
        assertFalse(hasAnyWarn(ctx.getStatusManager()));

        // The import map must contain the expected mapping
        Map<String, String> imports = mic.getImportMapCopy();
        assertEquals(1, imports.size());
        assertEquals(fqcn, imports.get(expectedStem));
        assertEquals(fqcn, mic.getImport(expectedStem));
    }

    /**
     * Utility method to check whether the StatusManager contains a WARN status whose message
     * includes the given substring.
     */
    private boolean hasWarnContaining(StatusManager sm, String fragment) {
        for (Status status : sm.getCopyOfStatusList()) {
            if (status.getLevel() == Status.WARN && status.getMessage().contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Utility method to check whether any WARN status was recorded.
     */
    private boolean hasAnyWarn(StatusManager sm) {
        for (Status status : sm.getCopyOfStatusList()) {
            if (status.getLevel() == Status.WARN) {
                return true;
            }
        }
        return false;
    }
}
