package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImportModelHandlerTest {

    /** Helper to create a fresh ContextBase for each test */
    private Context createContext() {
        return new ContextBase();
    }

    /** Helper to create a fresh ModelInterpretationContext */
    private ModelInterpretationContext createMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    /** --------------------------------------------------------------------
     *  1. Constructor & makeInstance
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructorAndMakeInstance() {
        Context ctx = createContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNotNull(handler);

        ModelHandlerBase instance = ImportModelHandler.makeInstance(ctx, null);
        assertTrue(instance instanceof ImportModelHandler);
        // the created instance must have the same context that we passed
        assertSame(ctx, instance.getContext());
    }

    /** --------------------------------------------------------------------
     *  2. getSupportedModelClass
     * -------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        Context ctx = createContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  3. extractStem – normal and edge cases
     * -------------------------------------------------------------------- */
    @Test
    public void testExtractStemNormal() {
        Context ctx = createContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);

        assertEquals("List", handler.extractStem("java.util.List"));
        assertEquals("Foo", handler.extractStem(".Foo")); // leading dot
    }

    @Test
    public void testExtractStemEdgeCases() {
        Context ctx = createContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);

        // null input
        assertNull(handler.extractStem(null));

        // no dot
        assertNull(handler.extractStem("NoDotClassName"));

        // trailing dot
        assertNull(handler.extractStem("com.example."));
    }

    /** --------------------------------------------------------------------
     *  4. handle – successful import
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleAddsImportWhenClassNameIsValid() throws Exception {
        Context ctx = createContext();
        ModelInterpretationContext mic = createMic(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("java.util.ArrayList");

        handler.handle(mic, model);

        // stem should be "ArrayList" and the import map must contain the entry
        Map<String, String> imports = mic.getImportMapCopy();
        assertEquals(1, imports.size());
        assertEquals("java.util.ArrayList", imports.get("ArrayList"));
    }

    /** --------------------------------------------------------------------
     *  5. handle – empty / null className triggers warning, no import added
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleWarnsOnEmptyClassName() throws Exception {
        Context ctx = createContext();
        ModelInterpretationContext mic = createMic(ctx);

        // Spy on the handler to verify that addWarn is called with the correct message
        ImportModelHandler realHandler = new ImportModelHandler(ctx);
        ImportModelHandler handlerSpy = Mockito.spy(realHandler);

        ImportModel model = new ImportModel();
        model.setClassName("   "); // all spaces – OptionHelper treats this as empty

        handlerSpy.handle(mic, model);

        // verify warning
        verify(handlerSpy).addWarn("Empty className not allowed");

        // ensure no import was recorded
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  6. handle – malformed className (no dot) triggers warning, no import
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleWarnsOnMalformedClassName() throws Exception {
        Context ctx = createContext();
        ModelInterpretationContext mic = createMic(ctx);

        ImportModelHandler realHandler = new ImportModelHandler(ctx);
        ImportModelHandler handlerSpy = Mockito.spy(realHandler);

        ImportModel model = new ImportModel();
        model.setClassName("MalformedClassName"); // no dot

        handlerSpy.handle(mic, model);

        // Expected warning message contains the original class name
        verify(handlerSpy).addWarn("[MalformedClassName] could not be imported due to incorrect format");

        // No import should be added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  7. handle – null className triggers warning, no import
     * -------------------------------------------------------------------- */
    @Test
    public void testHandleWarnsOnNullClassName() throws Exception {
        Context ctx = createContext();
        ModelInterpretationContext mic = createMic(ctx);

        ImportModelHandler realHandler = new ImportModelHandler(ctx);
        ImportModelHandler handlerSpy = Mockito.spy(realHandler);

        ImportModel model = new ImportModel();
        model.setClassName(null); // explicit null

        handlerSpy.handle(mic, model);

        verify(handlerSpy).addWarn("Empty className not allowed");
        assertTrue(mic.getImportMapCopy().isEmpty());
    }
}
