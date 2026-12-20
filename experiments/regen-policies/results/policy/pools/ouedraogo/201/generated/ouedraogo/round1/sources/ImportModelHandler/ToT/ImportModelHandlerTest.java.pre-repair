package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /**
     * Helper that creates a fresh ImportModelHandler with a {@code null} Context.
     * The Logback code tolerates a null Context for the purpose of these unit tests
     * because the handler only uses the Context for status reporting.
     */
    private ImportModelHandler newHandler() {
        return new ImportModelHandler((Context) null);
    }

    /**
     * Helper that creates a fresh ModelInterpretationContext with a {@code null} Context.
     * The context is not needed for the import handling logic which only manipulates
     * the internal import map of the MIC.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testMakeInstance_returnsImportModelHandler() {
        ModelHandlerBase handler = ImportModelHandler.makeInstance(null, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ImportModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ImportModelHandler handler = newHandler();
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testExtractStem_validClassName() {
        ImportModelHandler handler = newHandler();
        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
    }

    @Test
    public void testExtractStem_multipleDots() {
        ImportModelHandler handler = newHandler();
        assertEquals("Leaf", handler.extractStem("a.b.c.Leaf"));
    }

    @Test
    public void testExtractStem_noDotReturnsNull() {
        ImportModelHandler handler = newHandler();
        assertNull(handler.extractStem("NoDotClass"));
    }

    @Test
    public void testExtractStem_nullInput() {
        ImportModelHandler handler = newHandler();
        assertNull(handler.extractStem(null));
    }

    @Test
    public void testExtractStem_trailingDotReturnsNull() {
        ImportModelHandler handler = newHandler();
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testHandle_emptyClassNameProducesNoImport() throws ModelHandlerException {
        ImportModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("");               // empty string
        handler.handle(mic, model);

        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_blankClassNameProducesNoImport() throws ModelHandlerException {
        ImportModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("   ");            // only spaces
        handler.handle(mic, model);

        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_invalidFormatProducesNoImport() throws ModelHandlerException {
        ImportModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("InvalidFormat");  // no dot, cannot extract stem
        handler.handle(mic, model);

        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandle_validImportIsRecorded() throws ModelHandlerException {
        ImportModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        String fqcn = "org.example.project.Service";
        model.setClassName(fqcn);
        handler.handle(mic, model);

        // The import map should contain the stem "Service" mapped to the full class name
        assertEquals(fqcn, mic.getImport("Service"));
        assertEquals(1, mic.getImportMapCopy().size());
    }

    @Test
    public void testHandle_classNameWithMultipleDots() throws ModelHandlerException {
        ImportModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        String fqcn = "com.company.module.submodule.Component";
        model.setClassName(fqcn);
        handler.handle(mic, model);

        assertEquals(fqcn, mic.getImport("Component"));
        assertEquals(1, mic.getImportMapCopy().size());
    }
}
