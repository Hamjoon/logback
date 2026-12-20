package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_getRuleStore_Test {

    @Mock
    Context // mocked Context supplied to the configurator
    mockContext;

    // instance under test
    private TestConfigurator configurator;

    /**
     * Concrete implementation of the abstract class under test.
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

        /**
         * Override {@code setContext} to allow resetting the context to {@code null}
         * during tests. The original implementation in {@code ContextAwareBase}
         * forbids a second call, which caused the failure in
         * {@code testRuleStoreCreatedWhenContextIsNull}.
         */
        @Override
        public void setContext(Context context) {
            // Directly assign the field, bypassing the guard in ContextAwareBase.
            // The field is protected in ContextAwareBase, so we can access it here.
            this.context = context;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides setContext(Context) to inject the context.
        configurator.setContext(mockContext);
    }

    /* Helper to manipulate the private `ruleStore` field via reflection.   */
    private void setPrivateRuleStore(RuleStore store) throws Exception {
        Field field = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        field.setAccessible(true);
        field.set(configurator, store);
    }

    private RuleStore getPrivateRuleStore() throws Exception {
        Field field = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        field.setAccessible(true);
        return (RuleStore) field.get(configurator);
    }

    @Test
    @DisplayName("getRuleStore() lazily creates a SimpleRuleStore with the injected Context")
    void testRuleStoreIsCreatedLazilyAndHasCorrectContext() {
        // At this point ruleStore is null (cannot be accessed directly, but we can infer by behaviour).
        RuleStore firstCall = configurator.getRuleStore();
        // Verify that the returned object is a SimpleRuleStore.
        assertTrue(firstCall instanceof SimpleRuleStore, "Expected a SimpleRuleStore to be created on first call");
        // Verify that the SimpleRuleStore received the same Context that we injected.
        SimpleRuleStore simpleStore = (SimpleRuleStore) firstCall;
        assertSame(mockContext, simpleStore.getContext(), "SimpleRuleStore should hold the same Context that was set on the configurator");
    }

    @Test
    @DisplayName("Subsequent calls to getRuleStore() return the same instance")
    void testRuleStoreIsSingletonWithinConfigurator() {
        RuleStore first = configurator.getRuleStore();
        RuleStore second = configurator.getRuleStore();
        // The two references must point to the exact same object.
        assertSame(first, second, "Multiple invocations should return the same RuleStore instance");
    }

    @Test
    @DisplayName("RuleStore creation works even when Context is null")
    void testRuleStoreCreatedWhenContextIsNull() {
        // Explicitly set the context to null using the overridden method.
        configurator.setContext(null);
        RuleStore store = configurator.getRuleStore();
        assertNotNull(store, "A RuleStore instance must be returned even when Context is null");
        assertTrue(store instanceof SimpleRuleStore, "The created RuleStore should still be a SimpleRuleStore");
        // SimpleRuleStore allows a null context; we just ensure no NPE was thrown.
        SimpleRuleStore simpleStore = (SimpleRuleStore) store;
        assertNull(simpleStore.getContext(), "When configurator's context is null, SimpleRuleStore should hold a null context");
    }

    @Test
    @DisplayName("Returned RuleStore is of type SimpleRuleStore")
    void testReturnedRuleStoreIsSimpleRuleStore() {
        RuleStore store = configurator.getRuleStore();
        assertEquals("SimpleRuleStore", store.getClass().getSimpleName(), "The concrete class name of the returned RuleStore must be SimpleRuleStore");
    }

    @Test
    @DisplayName("Custom RuleStore injected via reflection is returned unchanged")
    void testCustomRuleStoreViaReflection() throws Exception {
        // Create a mock RuleStore and inject it directly.
        RuleStore mockStore = mock(RuleStore.class);
        setPrivateRuleStore(mockStore);
        // The configurator should now return the mock without creating a new one.
        RuleStore result = configurator.getRuleStore();
        assertSame(mockStore, result, "When ruleStore is pre‑set via reflection, getRuleStore() must return that exact instance");
    }

    @Test
    @DisplayName("After resetting internal ruleStore to null, a new SimpleRuleStore is created")
    void testRuleStoreRecreationAfterManualReset() throws Exception {
        // First call creates the initial SimpleRuleStore (instance A).
        RuleStore firstInstance = configurator.getRuleStore();
        assertTrue(firstInstance instanceof SimpleRuleStore, "Initial instance should be SimpleRuleStore");
        // Reset the private field to null to simulate a manual reset.
        setPrivateRuleStore(null);
        assertNull(getPrivateRuleStore(), "Internal ruleStore field should be null after reset");
        // Second call should create a fresh SimpleRuleStore (instance B).
        RuleStore secondInstance = configurator.getRuleStore();
        assertTrue(secondInstance instanceof SimpleRuleStore, "Second instance should also be SimpleRuleStore");
        assertNotSame(firstInstance, secondInstance, "A new SimpleRuleStore must be created after the internal field is reset");
    }
}
