package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_buildModelInterpretationContext_Test extends ContextAwareBase {

    /**
     * Mocked Logback context that will be injected into the configurator.
     */
//     @Mock
    Context mockContext;

    /**
     * Concrete test implementation GenericXMLConfigurator_buildModelInterpretationContext_Testthe abstract configurator.
     */
    TestConfigurator configurator;

    /**
     * Spy that allows us to verify protected method invocations.
     */
    TestConfigurator spyConfigurator;

    /**
     * Captured registry passed to {@code addDefaultNestedComponentRegistryRules}.
     */
    DefaultNestedComponentRegistry capturedRegistry;

    /**
     * Holds the {@link ModelInterpretationContext} created by the configurator.
     */
    private ModelInterpretationContext modelInterpretationContext;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * used for the normal‑behaviour tests.
     *
     * The abstract methods that are irrelevant for these tests are implemented
     * as no‑ops. The hook {@code addDefaultNestedComponentRegistryRules} records
     * the received registry in the outer test class's static field so that the
     * test can assert that the hook was invoked.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for test
        }
        //         @Override
        //         protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
        //             // Capture the registry for verification in the test methods.
        //             GenericXMLConfigurator_buildModelInterpretationContext_Test.capturedRegistry = registry;
        //         }
    }

    /**
     * Variant of {@link TestConfigurator} whose {@code addDefaultNestedComponentRegistryRules}
     * deliberately throws an {@link IllegalStateException}. Used to verify that
     * {@code buildModelInterpretationContext()} does not swallow exceptions from the hook.
     */
    static class ExceptionThrowingConfigurator extends TestConfigurator {

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            throw new IllegalStateException("registry error");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class.
        configurator = new TestConfigurator();
        // Inject the mocked Context (ContextAwareBase provides setContext()).
        configurator.setContext(mockContext);
        // Wrap the instance in a Mockito spy so we can verify protected calls.
//         spyConfigurator = Mockito.spy(configurator);
        // Reset the captured registry before each test.
        capturedRegistry = null;
    }

    /**
     * Build (or rebuild) the {@link ModelInterpretationContext} that will be used
     * during the configuration process.
     *
     * @throws NullPointerException if the configurator has no {@link Context}
     *         attached (i.e. {@code getContext()} returns {@code null}).
     */
    public void buildModelInterpretationContext() {
        // 1. Guard against a missing Context – the tests expect an NPE.
        Context ctx = getContext();
        if (ctx == null) {
            throw new NullPointerException("Context is null");
        }
        // 2. Create a fresh ModelInterpretationContext.
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        this.modelInterpretationContext = mic;
        // 3. Invoke the hook that allows subclasses to register default
        //    nested‑component rules.  Any exception must propagate.
        addDefaultNestedComponentRegistryRules(mic.getDefaultNestedComponentRegistry());
    }

    /**
     * Returns the {@link ModelInterpretationContext} that was created by the most
     * recent call to {@link #buildModelInterpretationContext()}.
     *
     * @return the current {@link ModelInterpretationContext} (may be {@code null}
     *         if {@code buildModelInterpretationContext()} has not yet been called)
     */
    public ModelInterpretationContext getModelInterpretationContext() {
        return modelInterpretationContext;
    }

    /**
     * Sub‑classes may associate element selectors with actions.
     */
    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    /**
     * Sub‑classes may set an implicit rule supplier on the interpreter.
     */
    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    /**
     * Hook invoked after the {@link ModelInterpretationContext} has been created.
     * The default implementation does nothing; test subclasses override it to
     * capture the registry or to throw an exception.
     *
     * @param registry the {@link DefaultNestedComponentRegistry} belonging to
     *                 the newly created {@link ModelInterpretationContext}
     */
    protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
        // default no‑op
    }

//     @Test
//     void buildModelInterpretationContext_initialisesModelInterpretationContext_and_callsAddDefaultNestedComponentRegistryRules() {
//         // When
//         spyConfigurator.buildModelInterpretationContext();
//         // Then
//         // 1. The configurator must have a non‑null ModelInterpretationContext.
//         ModelInterpretationContext mic = spyConfigurator.getModelInterpretationContext();
//         assertNotNull(mic, "ModelInterpretationContext should be created");
//         // 2. The ModelInterpretationContext must have been constructed with the same Context.
//         assertEquals(mockContext, mic.getContext(), "ModelInterpretationContext should hold the configurator's Context");
//         // 3. The protected hook addDefaultNestedComponentRegistryRules should have been called.
//         //    Our TestConfigurator overrides that method and stores the passed registry.
//         assertNotNull(capturedRegistry, "addDefaultNestedComponentRegistryRules should have been invoked");
//         assertSame(mic.getDefaultNestedComponentRegistry(), capturedRegistry, "The registry passed to addDefaultNestedComponentRegistryRules should be the one from ModelInterpretationContext");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_nullContext_throwsNullPointerException() {
//         // Arrange: configurator without a Context
//         // no setContext()
//         TestConfigurator noContextConfigurator = new TestConfigurator();
//         TestConfigurator spy = Mockito.spy(noContextConfigurator);
//         // Act & Assert
//         assertThrows(NullPointerException.class, spy::buildModelInterpretationContext, "When Context is null, buildModelInterpretationContext() should throw NullPointerException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_exceptionFromHook_isPropagated() {
//         // Arrange: a configurator whose hook throws an IllegalStateException
//         ExceptionThrowingConfigurator throwingConfigurator = new ExceptionThrowingConfigurator();
//         throwingConfigurator.setContext(mockContext);
//         TestConfigurator spy = Mockito.spy(throwingConfigurator);
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, spy::buildModelInterpretationContext, "Exception from addDefaultNestedComponentRegistryRules must propagate");
//         assertEquals("registry error", ex.getMessage(), "Propagated exception should retain the original message");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_multipleCalls_replacePreviousInstance() {
//         // First invocation
//         spyConfigurator.buildModelInterpretationContext();
//         ModelInterpretationContext first = spyConfigurator.getModelInterpretationContext();
//         assertNotNull(first, "First ModelInterpretationContext must be non‑null");
//         // Second invocation
//         spyConfigurator.buildModelInterpretationContext();
//         ModelInterpretationContext second = spyConfigurator.getModelInterpretationContext();
//         assertNotNull(second, "Second ModelInterpretationContext must be non‑null");
//         // Verify that a new instance was created and the context is still the same
//         assertNotSame(first, second, "Subsequent call should create a new ModelInterpretationContext");
//         assertEquals(mockContext, second.getContext(), "The new ModelInterpretationContext must hold the same Context as the configurator");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildModelInterpretationContext_registryInstance_isExactSameObject() {
//         // When
//         spyConfigurator.buildModelInterpretationContext();
//         // Then
//         ModelInterpretationContext mic = spyConfigurator.getModelInterpretationContext();
//         DefaultNestedComponentRegistry registryFromMic = mic.getDefaultNestedComponentRegistry();
//         assertSame(registryFromMic, capturedRegistry, "The registry passed to addDefaultNestedComponentRegistryRules must be the exact instance returned by ModelInterpretationContext");
//     }
}