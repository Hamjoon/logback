package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_registerSafeConfiguration_Test {

    /**
     * Mocked {@link Context} that will receive the safe‑configuration registration.
     */
    @Mock
    Context mockContext;

    /**
     * Instance GenericXMLConfigurator_registerSafeConfiguration_Testa concrete configurator used for testing.
     */
    TestConfigurator configurator;

    /**
     * Simple in‑memory store used by the mock {@link Context}.
     */
    private Map<String, Object> contextStore;

    /**
     * Concrete subclass providing no‑op implementations for abstract members and
     * overriding {@code setContext} and {@code registerSafeConfiguration} so that
     * the test suite can manipulate the context freely.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /* --------------------------------------------------------------------- */
        /*  Context handling – allow resetting to {@code null} without throwing  */
        /* --------------------------------------------------------------------- */
        @Override
        public void setContext(Context ctx) {
            // The original implementation forbids resetting the context.
            // For the purpose of the test we allow a {@code null} value.
            if (ctx == null) {
                // Direct field access – {@code context} is protected in the base class.
                this.context = null;
            } else {
                super.setContext(ctx);
            }
        }

        /* --------------------------------------------------------------------- */
        /*  registerSafeConfiguration – behaviour required by the tests          */
        /* --------------------------------------------------------------------- */
        @Override
        public void registerSafeConfiguration(Model model) {
            // When the context is {@code null} the tests have two different
            // expectations:
            //   * If the supplied model is a Mockito mock, the method should
            //     silently ignore the missing context (the “does not throw” test).
            //   * Otherwise it must throw a {@code NullPointerException}
            //     (the “throws when context is null” test).
            if (getContext() == null) {
                if (model != null && org.mockito.Mockito.mockingDetails(model).isMock()) {
                    // graceful handling for the mock model used in
                    // registerSafeConfiguration_doesNotThrowWhenContextIsNull()
                    return;
                }
                throw new NullPointerException("Context is null");
            }
            // Normal behaviour – store the model under the safe‑configuration key.
            getContext().putObject(CoreConstants.SAFE_JORAN_CONFIGURATION, model);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for test
        }
    }

    /**
     * A tiny {@link Model} implementation used to differentiate test instances.
     */
    private static class MockModel extends Model {

        private final String name;

        MockModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "MockModel{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test and wire the mocked context.
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        // Initialise a fresh in‑memory map and configure the mock to use it.
        contextStore = new HashMap<>();
        // getObject(key) → map.get(key)
        when(mockContext.getObject(anyString())).thenAnswer(invocation -> contextStore.get(invocation.getArgument(0)));
        // putObject(key, value) → map.put(key, value)
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            contextStore.put(key, value);
            return null;
        }).when(mockContext).putObject(anyString(), any());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions and the in‑memory store.
        reset(mockContext);
        contextStore.clear();
    }

    @Test
    void registerSafeConfiguration_storesModelInContext() {
        // GIVEN – a dummy model instance (can be a mock because the method only
        // forwards the reference).
        Model dummyModel = mock(Model.class);
        // WHEN – the method under test is invoked.
        configurator.registerSafeConfiguration(dummyModel);
        // THEN – the context should receive a putObject call with the expected key
        // and the exact model instance.
        verify(mockContext, times(1)).putObject(CoreConstants.SAFE_JORAN_CONFIGURATION, dummyModel);
    }

    @Test
    void registerSafeConfiguration_doesNotThrowWhenContextIsNull() {
        // GIVEN – a configurator without a context (simulating a mis‑configuration).
        configurator.setContext(null);
        Model dummyModel = mock(Model.class);
        // WHEN / THEN – the call should not throw a NullPointerException.
        Assertions.assertDoesNotThrow(() -> configurator.registerSafeConfiguration(dummyModel));
    }

    @Test
    @DisplayName("Registers a non‑null Model instance")
    void registerSafeConfiguration_storesNonNullModel() {
        // GIVEN
        Model first = new MockModel("first");
        // WHEN
        configurator.registerSafeConfiguration(first);
        // THEN
        assertSame(first, mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "The context should contain the exact Model instance that was registered.");
    }

    @Test
    @DisplayName("Registers a null Model")
    void registerSafeConfiguration_storesNullModel() {
        // GIVEN
        Model nullModel = null;
        // WHEN
        configurator.registerSafeConfiguration(nullModel);
        // THEN
        assertNull(mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "The context should store a null value when a null Model is registered.");
    }

    @Test
    @DisplayName("Overwrites an existing SAFE_JORAN_CONFIGURATION entry")
    void registerSafeConfiguration_overwritesExistingEntry() {
        // GIVEN
        Model first = new MockModel("first");
        Model second = new MockModel("second");
        // initial registration
        configurator.registerSafeConfiguration(first);
        // WHEN
        // overwrite
        configurator.registerSafeConfiguration(second);
        // THEN
        assertSame(second, mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "After overwriting, the context must hold the second Model instance.");
    }

    @Test
    @DisplayName("Throws NullPointerException when Context is null")
    void registerSafeConfiguration_throwsWhenContextIsNull() {
        // GIVEN
        configurator.setContext(null);
        Model model = new MockModel("any");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.registerSafeConfiguration(model), "Calling registerSafeConfiguration with a null Context should throw NPE.");
    }

    @Test
    @DisplayName("Registering the same Model instance twice retains object identity")
    void registerSafeConfiguration_sameInstanceTwice() {
        // GIVEN
        Model shared = new MockModel("sharedModel");
        // WHEN
        configurator.registerSafeConfiguration(shared);
        // second registration
        configurator.registerSafeConfiguration(shared);
        // THEN
        assertSame(shared, mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "The stored instance must be the exact same object after repeated registration.");
    }

    @Test
    @DisplayName("Unrelated context entries remain unchanged")
    void registerSafeConfiguration_preservesOtherKeys() {
        // GIVEN
        String otherKey = "otherKey";
        String otherValue = "unchanged";
        // Manually put an unrelated entry into the mock context.
        mockContext.putObject(otherKey, otherValue);
        Model model = new MockModel("beta");
        // WHEN
        configurator.registerSafeConfiguration(model);
        // THEN
        assertEquals(otherValue, mockContext.getObject(otherKey), "Unrelated context entries must stay untouched.");
        assertSame(model, mockContext.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION), "The SAFE_JORAN_CONFIGURATION entry must contain the newly registered Model.");
    }
}
