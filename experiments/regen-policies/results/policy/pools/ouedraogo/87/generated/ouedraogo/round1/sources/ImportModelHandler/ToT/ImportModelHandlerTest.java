package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Comprehensive JUnit4 test suite for {@link ImportModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and basic getters</li>
 *   <li>Static factory method {@code makeInstance}</li>
 *   <li>Supported model class reporting</li>
 *   <li>Stem extraction logic – normal, null, malformed inputs</li>
 *   <li>Handling of {@link ImportModel} with various className values
 *       (empty, null, whitespace, malformed, and valid)</li>
 *   <li>Verification that warnings are emitted via {@code addWarn}</li>
 *   <li>Verification that successful imports are recorded in {@link ModelInterpretationContext}</li>
 * </ul>
 *
 * No external mocking of Logback internal abstractions is performed;
 * a minimal {@link SimpleContext} implementation supplies the required {@link Context}
 * contract for the tests.
 */
public class ImportModelHandlerTest {

    /** Minimal {@link Context} implementation required for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = mock(StatusManager.class);

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private Context context;
    private ModelInterpretationContext mic;
    private ImportModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new ImportModelHandler(context);
    }

    @After
    public void tearDown() {
        context = null;
        mic = null;
        handler = null;
    }

    /** Helper to create a fresh ImportModel with the given className. */
    private ImportModel modelWithClassName(String className) {
        ImportModel m = new ImportModel();
        m.setClassName(className);
        return m;
    }

    // -------------------------------------------------------------------------
    // Constructor & basic getters
    // -------------------------------------------------------------------------

    @Test
    public void constructor_shouldStoreContext() {
        assertSame("Context supplied to constructor must be retrievable via getContext()",
                context, handler.getContext());
    }

    @Test
    public void makeInstance_shouldReturnImportModelHandlerWithSameContext() {
        ImportModelHandler created = (ImportModelHandler) ImportModelHandler.makeInstance(context, mic);
        assertNotNull(created);
        assertSame(context, created.getContext());
    }

    @Test
    public void getSupportedModelClass_shouldReturnImportModelClass() {
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    // -------------------------------------------------------------------------
    // extractStem tests
    // -------------------------------------------------------------------------

    @Test
    public void extractStem_nullInput_returnsNull() {
        assertNull(handler.extractStem(null));
    }

    @Test
    public void extractStem_noDot_returnsNull() {
        assertNull(handler.extractStem("SimpleClass"));
    }

    @Test
    public void extractStem_dotAtEnd_returnsNull() {
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void extractStem_validClassName_returnsStem() {
        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
        assertEquals("A", handler.extractStem("A.B.A"));
    }

    // -------------------------------------------------------------------------
    // handle(...) tests – error scenarios (warnings)
    // -------------------------------------------------------------------------

    @Test
    public void handle_emptyClassName_emitsWarningAndDoesNotImport() throws Exception {
        ImportModelHandler spy = spy(handler);
        ImportModel model = modelWithClassName("");
        spy.handle(mic, model);

        verify(spy).addWarn("Empty className not allowed");
        assertTrue("Import map must stay empty for empty className",
                mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void handle_nullClassName_emitsWarningAndDoesNotImport() throws Exception {
        ImportModelHandler spy = spy(handler);
        ImportModel model = modelWithClassName(null);
        spy.handle(mic, model);

        verify(spy).addWarn("Empty className not allowed");
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void handle_whitespaceClassName_emitsWarningAndDoesNotImport() throws Exception {
        ImportModelHandler spy = spy(handler);
        ImportModel model = modelWithClassName("   \t  ");
        spy.handle(mic, model);

        verify(spy).addWarn("Empty className not allowed");
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void handle_malformedClassName_NoDot_emitsWarningAndDoesNotImport() throws Exception {
        ImportModelHandler spy = spy(handler);
        ImportModel model = modelWithClassName("NoDotClassName");
        spy.handle(mic, model);

        verify(spy).addWarn("[NoDotClassName] could not be imported due to incorrect format");
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void handle_malformedClassName_DotAtEnd_emitsWarningAndDoesNotImport() throws Exception {
        ImportModelHandler spy = spy(handler);
        ImportModel model = modelWithClassName("com.example.");
        spy.handle(mic, model);

        verify(spy).addWarn("[com.example.] could not be imported due to incorrect format");
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    // -------------------------------------------------------------------------
    // handle(...) tests – successful import
    // -------------------------------------------------------------------------

    @Test
    public void handle_validClassName_addsImportAndDoesNotWarn() throws Exception {
        ImportModelHandler spy = spy(handler);
        String fqcn = "org.example.MyAwesomeClass";
        ImportModel model = modelWithClassName(fqcn);
        spy.handle(mic, model);

        // No warning should be emitted
        verify(spy, never()).addWarn(anyString());

        // Import map must contain the stem -> fully qualified class name mapping
        Map<String, String> imports = mic.getImportMapCopy();
        assertThat(imports, hasKey("MyAwesomeClass"));
        assertEquals(fqcn, imports.get("MyAwesomeClass"));
    }

    // -------------------------------------------------------------------------
    // Integration style test – full flow with multiple models
    // -------------------------------------------------------------------------

    @Test
    public void handle_multipleImports_accumulatesCorrectly() throws Exception {
        ImportModelHandler spy = spy(handler);

        String[] fqcnArray = {
                "a.b.C1",
                "x.y.Zed",
                "simple.ClassName"
        };

        for (String fqcn : fqcnArray) {
            spy.handle(mic, modelWithClassName(fqcn));
        }

        // Verify no warnings were emitted for any of the valid imports
        verify(spy, never()).addWarn(anyString());

        Map<String, String> imports = mic.getImportMapCopy();
        assertEquals(3, imports.size());
        assertEquals("C1", imports.get("C1"));
        assertEquals("Zed", imports.get("Zed"));
        assertEquals("simple.ClassName", imports.get("ClassName"));
    }
}
