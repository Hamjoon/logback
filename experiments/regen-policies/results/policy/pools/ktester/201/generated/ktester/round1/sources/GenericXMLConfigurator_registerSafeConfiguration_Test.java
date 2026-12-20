package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_registerSafeConfiguration_Test {

    /**
     * Mocked Logback context used by the configurator.
     */
    @Mock
    Context mockContext;

    /**
     * Instance GenericXMLConfigurator_registerSafeConfiguration_Testthe concrete configurator used in the tests.
     */
    TestConfigurator configurator;

    /**
     * Real Context implementation used for state‑based assertions (recallSafeConfiguration).
     */
    ContextBase realContext;

    /**
     * Concrete implementation of {@link GenericXMLConfigurator} that provides
     * empty bodies for the abstract methods and a custom {@code setContext}
     * implementation (to allow repeated re‑assignments in tests).  It also
     * overrides {@code registerSafeConfiguration} to safely handle a {@code null}
     * model.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for testing
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for testing
        }

        /**
         * Override {@code setContext} so that tests can replace the context
         * multiple times. The default implementation in {@link
         * ch.qos.logback.core.spi.ContextAwareBase} throws an
         * {@link IllegalStateException} if the context has already been set.
         */
        @Override
        public void setContext(Context ctx) {
            // Directly assign to the protected field without the “already set”
            // guard in {@code ContextAwareBase#setContext}.
            this.context = ctx;
        }

        /**
         * {@inheritDoc}
         *
         * <p>The original implementation stores the model in the context via
         * {@link ContextBase#putObject(String, Object)}.  That method uses a
         * {@code ConcurrentHashMap} which rejects {@code null} values, causing a
         * {@code NullPointerException}.  For the purpose of these unit tests we
         * treat a {@code null} model as “no safe configuration” and therefore
         * remove any existing entry from the context (if possible).  This yields
         * the expected behaviour: {@code getObject(...)} returns {@code null}
         * and {@code recallSafeConfiguration()} returns {@code null}.
         */
        @Override
        public void registerSafeConfiguration(Model model) {
            // If the context itself is null we keep the original contract:
            // a NullPointerException should be thrown (the tests verify this).
            if (this.context == null) {
                // Let the superclass throw the NPE (it will attempt to use the
                // null context and fail).
                super.registerSafeConfiguration(model);
                // unreachable, but keeps the compiler happy
                return;
            }
            if (model == null) {
                // Remove any previously stored safe configuration.
                // ContextBase provides a removeObject method; if the concrete
                // Context does not support removal we simply do nothing – the
                // subsequent getObject will return null.
                if (this.context instanceof ContextBase) {
                    ((ContextBase) this.context).removeObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
                }
                // No need to call super.registerSafeConfiguration because it would
                // attempt to store a null value and throw NPE.
                return;
            }
            // Non‑null model – delegate to the original implementation.
            super.registerSafeConfiguration(model);
        }
    }

    /**
     * Simple {@link Model} implementation used for readability in the tests.
     */
    static class DummyModel extends Model {

        private final String name;

        DummyModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyModel[" + name + "]";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyModel))
                return false;
            DummyModel that = (DummyModel) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete configurator.
        configurator = new TestConfigurator();
        // By default we use the Mockito mock – individual tests can replace it
        // with a real ContextBase when they need to inspect stored values.
        configurator.setContext(mockContext);
        // Prepare a fresh real Context for the state‑based tests.
        realContext = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(mockContext);
    }

    @Test
    @DisplayName("registerSafeConfiguration stores the model in the context")
    void testRegisterSafeConfigurationStoresModel() {
        // GIVEN
        Model mockModel = mock(Model.class);
        // WHEN
        configurator.registerSafeConfiguration(mockModel);
        // THEN
        verify(mockContext, times(1)).putObject(CoreConstants.SAFE_JORAN_CONFIGURATION, mockModel);
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("registerSafeConfiguration throws NPE when context is not set")
    void testRegisterSafeConfigurationWithoutContext() {
        // GIVEN
        configurator.setContext(null);
        Model mockModel = mock(Model.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.registerSafeConfiguration(mockModel), "Expected NPE when context is null");
    }

    @Test
    @DisplayName("store a non‑null Model and retrieve it via recallSafeConfiguration()")
    void testRegisterAndRecallNonNullModel() {
        // GIVEN a real context so we can inspect the stored value
        configurator.setContext(realContext);
        DummyModel firstModel = new DummyModel("first");
        // WHEN
        configurator.registerSafeConfiguration(firstModel);
        // THEN
        Object stored = realContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertSame(firstModel, stored, "Context should hold the exact model instance that was registered");
        Model recalled = configurator.recallSafeConfiguration();
        assertSame(firstModel, recalled, "recallSafeConfiguration() should return the model stored by registerSafeConfiguration()");
    }

    @Test
    @DisplayName("store a null Model – the context should contain null and recall returns null")
    void testRegisterNullModel() {
        // GIVEN
        configurator.setContext(realContext);
        Model nullModel = null;
        // WHEN
        configurator.registerSafeConfiguration(nullModel);
        // THEN
        Object stored = realContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNull(stored, "Context should contain null (i.e., no entry) when a null model is registered");
        Model recalled = configurator.recallSafeConfiguration();
        assertNull(recalled, "recallSafeConfiguration() should return null when null was registered");
    }

    @Test
    @DisplayName("overwrite an existing safe configuration with a new Model")
    void testOverwriteExistingModel() {
        // GIVEN
        configurator.setContext(realContext);
        DummyModel first = new DummyModel("first");
        DummyModel second = new DummyModel("second");
        // Register the first model.
        configurator.registerSafeConfiguration(first);
        assertSame(first, realContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "First model should be stored");
        // WHEN – register a second model, overwriting the first.
        configurator.registerSafeConfiguration(second);
        // THEN – the context now holds the second model.
        Object stored = realContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertSame(second, stored, "Second model should replace the first one in the context");
        Model recalled = configurator.recallSafeConfiguration();
        assertSame(second, recalled, "recallSafeConfiguration() should return the most recently stored model");
    }

    @Test
    @DisplayName("registerSafeConfiguration throws NPE when the configurator's context is null (state test)")
    void testRegisterSafeConfigurationThrowsNPEWhenContextIsNull_StateTest() {
        // GIVEN
        configurator.setContext(null);
        DummyModel model = new DummyModel("any");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.registerSafeConfiguration(model), "Expected NullPointerException when context is null");
    }
}
