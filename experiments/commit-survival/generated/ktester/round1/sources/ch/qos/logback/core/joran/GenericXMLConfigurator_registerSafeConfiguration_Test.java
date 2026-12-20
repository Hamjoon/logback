package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.CoreConstants.SAFE_JORAN_CONFIGURATION;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_registerSafeConfiguration_Test {

    /**
     * Mocked {@link Context} that will receive the safe‑configuration object.
     */
    @Mock
    Context contextMock;

    /**
     * Instance of the concrete test configurator.
     */
    TestConfigurator configurator;

    /**
     * Simple in‑memory store used to emulate {@link Context}'s put/get behaviour.
     */
    private final Map<String, Object> contextStore = new HashMap<>();

    /**
     * Minimal concrete subclass of {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for testing
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // inject the mocked context
        configurator.setContext(contextMock);
        // --------------------------------------------------------------------
        // Stub Context's putObject / getObject so that we can later call
        // recallSafeConfiguration() and obtain the value that was stored.
        // Mark the stubbings as lenient because some tests do not need them
        // (e.g., the test that creates a configurator without a context).
        // --------------------------------------------------------------------
        // putObject stores the value in the local map.
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            contextStore.put(key, value);
            return null;
        }).when(contextMock).putObject(anyString(), any());
        // getObject retrieves the value from the local map.
        lenient().when(contextMock.getObject(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return contextStore.get(key);
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the simulated context store between tests
        contextStore.clear();
    }

    @Test
    void registerSafeConfiguration_storesModelInContext() {
        // GIVEN
        Model modelMock = mock(Model.class);
        // WHEN
        configurator.registerSafeConfiguration(modelMock);
        // THEN
        verify(contextMock).putObject(SAFE_JORAN_CONFIGURATION, modelMock);
    }

    // -------------------------------------------------------------------------
    @Test
    void registerSafeConfiguration_nonNullModel_isStoredAndRecallable() {
        // GIVEN
        Model model = mock(Model.class);
        // WHEN
        configurator.registerSafeConfiguration(model);
        // THEN
        // verify that the context received the correct putObject call
        verify(contextMock).putObject(SAFE_JORAN_CONFIGURATION, model);
        // recallSafeConfiguration should return the same instance
        Model recalled = configurator.recallSafeConfiguration();
        assertSame(model, recalled, "The recalled model must be the same instance that was registered");
    }

    // -------------------------------------------------------------------------
    @Test
    void registerSafeConfiguration_nullModel_isStoredAsNull() {
        // GIVEN
        Model nullModel = null;
        // WHEN
        configurator.registerSafeConfiguration(nullModel);
        // THEN
        verify(contextMock).putObject(SAFE_JORAN_CONFIGURATION, null);
        Model recalled = configurator.recallSafeConfiguration();
        assertNull(recalled, "recallSafeConfiguration() must return null when a null model was registered");
    }

    // -------------------------------------------------------------------------
    @Test
    void registerSafeConfiguration_multipleCalls_lastOneWins() {
        // GIVEN
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        // WHEN – first registration
        configurator.registerSafeConfiguration(first);
        // THEN – first value is stored
        assertSame(first, configurator.recallSafeConfiguration(), "After first registration, recall should return the first model");
        // WHEN – second registration (overwrites)
        configurator.registerSafeConfiguration(second);
        // THEN – second value replaces the first
        verify(contextMock, times(2)).putObject(eq(SAFE_JORAN_CONFIGURATION), any());
        assertSame(second, configurator.recallSafeConfiguration(), "After second registration, recall should return the second model, not the first");
    }

    // -------------------------------------------------------------------------
    @Test
    void registerSafeConfiguration_withoutContext_throwsNullPointerException() {
        // GIVEN – a configurator whose context has NOT been set
        // no setContext()
        TestConfigurator noContextConfigurator = new TestConfigurator();
        Model model = mock(Model.class);
        // WHEN / THEN – expect NPE because ContextAwareBase requires a non‑null context
        assertThrows(NullPointerException.class, () -> noContextConfigurator.registerSafeConfiguration(model), "registerSafeConfiguration should throw NPE when the configurator's context is null");
    }
}
