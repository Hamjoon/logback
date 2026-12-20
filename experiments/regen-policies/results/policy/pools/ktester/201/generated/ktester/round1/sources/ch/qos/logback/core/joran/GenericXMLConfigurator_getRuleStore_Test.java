package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;

// @ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_getRuleStore_Test implements ContextAware {

//     @Mock
    private Context mockContext;

    private TestConfigurator configurator;

    /**
     * The {@link Context} associated with this object.  The field is declared
     * {@code protected} so that the test suite can obtain it via reflection.
     */
    protected Context context;

    /**
     * Concrete subclass used only for testing the abstract GenericXMLConfigurator.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // no‑op for test
//         }

//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // no‑op for test
//         }

//         @Override
//         protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
//             // no‑op for test
//         }
        // The method addDefaultNestedComponentRegistryRules is already concrete in the
        // parent class, so we do not need to override it here.
    }

    /**
     * Minimal stub RuleStore used to verify that a pre‑set instance is returned.
     * Extending {@link SimpleRuleStore} gives us a concrete implementation without
     * having to re‑implement every abstract method of {@link RuleStore}.
     */
//     private static class MyRuleStore extends SimpleRuleStore {

        // SimpleRuleStore requires a Context in its constructor; we pass null because
        // the tests do not depend on the stored context.
        public MyRuleStore() {
            super(null);
        }
        // No additional behaviour required for the tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase (the superclass) provides setContext(Context)
        configurator.setContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the configurator reference to help GC and avoid test interference.
        configurator = null;
    }

//     @Test
//     void getRuleStore_createsSimpleRuleStoreWhenNull() {
//         // Act
//         RuleStore rs = configurator.getRuleStore();
//         // Assert
//         assertNotNull(rs, "RuleStore should not be null after first call");
//         assertTrue(rs instanceof SimpleRuleStore, "The created RuleStore should be an instance of SimpleRuleStore");
//     }

//     @Test
//     void getRuleStore_returnsSameInstanceOnSubsequentCalls() {
//         // Act
//         RuleStore firstCall = configurator.getRuleStore();
//         RuleStore secondCall = configurator.getRuleStore();
//         // Assert
//         assertSame(firstCall, secondCall, "Subsequent calls to getRuleStore() must return the same instance");
//     }

//     @Test
//     void getRuleStore_returnsPreSetRuleStoreViaReflection() throws Exception {
//         // Arrange: inject a custom RuleStore instance
//         MyRuleStore customStore = new MyRuleStore();
//         Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
//         ruleStoreField.setAccessible(true);
//         ruleStoreField.set(configurator, customStore);
//         // Act
//         RuleStore returned = configurator.getRuleStore();
//         // Assert
//         assertSame(customStore, returned, "When ruleStore field is pre‑set, getRuleStore() must return that exact instance");
//         assertTrue(returned instanceof MyRuleStore, "Returned instance should be of type MyRuleStore");
//     }

//     @Test
//     void getRuleStore_createsSimpleRuleStoreEvenIfContextIsNull() throws Exception {
//         // Arrange: create a configurator without setting a context
//         // no setContext()
//         TestConfigurator cfgNoContext = new TestConfigurator();
//         // Ensure the inherited context field is indeed null
//         Field ctxField = ch.qos.logback.core.spi.ContextAwareBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         assertNull(ctxField.get(cfgNoContext), "Context should be null before the call");
//         // Act
//         RuleStore rs = cfgNoContext.getRuleStore();
//         // Assert
//         assertNotNull(rs, "RuleStore must not be null even when context is null");
//         assertTrue(rs instanceof SimpleRuleStore, "Returned RuleStore should be a SimpleRuleStore");
//         // Verify that SimpleRuleStore stored a null context (reflection on its field)
//         Field simpleCtx = SimpleRuleStore.class.getDeclaredField("context");
//         simpleCtx.setAccessible(true);
//         assertNull(simpleCtx.get(rs), "SimpleRuleStore should have a null context");
//     }

//     @Test
//     void getRuleStore_multipleSequentialCallsReturnSameInstance() {
//         RuleStore first = configurator.getRuleStore();
//         RuleStore second = configurator.getRuleStore();
//         RuleStore third = configurator.getRuleStore();
//         assertSame(first, second, "Second call should return same instance as first");
//         assertSame(second, third, "Third call should return same instance as second");
//         assertTrue(first instanceof SimpleRuleStore, "The lazily created instance should be a SimpleRuleStore");
//     }

//     @Test
//     void getRuleStore_contextIsFrozenAtCreationTime() throws Exception {
//         // Arrange: configurator with *no* context initially
//         // context == null
//         TestConfigurator cfg = new TestConfigurator();
//         // First call creates SimpleRuleStore with null context
//         RuleStore firstStore = cfg.getRuleStore();
//         // Now set a (mock) context after the RuleStore has been created
//         cfg.setContext(mockContext);
//         // Retrieve again – should be the same instance
//         RuleStore secondStore = cfg.getRuleStore();
//         assertSame(firstStore, secondStore, "RuleStore instance must not be recreated after context change");
//         // Verify that the stored context inside SimpleRuleStore is still null
//         Field simpleCtx = SimpleRuleStore.class.getDeclaredField("context");
//         simpleCtx.setAccessible(true);
//         Object storedCtx = simpleCtx.get(firstStore);
//         assertNull(storedCtx, "Context inside SimpleRuleStore should remain null after configurator context is later set");
//     }

//     @Test
//     void getRuleStore_concurrentCallsAllReturnSameInstance() throws Exception {
//         int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         try {
//             List<Callable<RuleStore>> tasks = Collections.nCopies(threadCount, (Callable<RuleStore>) configurator::getRuleStore);
//             List<Future<RuleStore>> futures = executor.invokeAll(tasks);
//             Set<RuleStore> distinct = new HashSet<>();
//             for (Future<RuleStore> f : futures) {
//                 distinct.add(f.get());
//             }
//             assertEquals(1, distinct.size(), "All concurrent calls should return the exact same RuleStore instance");
//             RuleStore theOnly = distinct.iterator().next();
//             assertTrue(theOnly instanceof SimpleRuleStore, "The shared instance should be a SimpleRuleStore");
//         } finally {
//             executor.shutdownNow();
//         }
//     }

//     @Test
//     void getRuleStore_recreatesAfterManualClear() throws Exception {
//         // First creation
//         RuleStore first = configurator.getRuleStore();
//         // Use reflection to reset the private field to null
//         Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
//         ruleStoreField.setAccessible(true);
//         ruleStoreField.set(configurator, null);
//         // Second creation – should be a new instance
//         RuleStore second = configurator.getRuleStore();
//         assertNotSame(first, second, "A new RuleStore instance must be created after the field is cleared");
//         assertTrue(second instanceof SimpleRuleStore, "The newly created instance should be a SimpleRuleStore");
//     }

//     @Test
//     void getRuleStore_ignoresExceptionsFromContextDuringConstruction() throws Exception {
//         // Create a Context mock that throws on any method call
//         Context explodingContext = org.mockito.Mockito.mock(Context.class);
//         // any method that might be called
//         org.mockito.Mockito.doThrow(new RuntimeException("boom")).when(explodingContext).getName();
//         // Set this exploding context on the configurator
//         configurator.setContext(explodingContext);
//         // Act – SimpleRuleStore constructor only stores the reference, no method call
//         RuleStore rs = configurator.getRuleStore();
//         // Assert – no exception should have propagated
//         assertNotNull(rs, "RuleStore should still be created even if Context methods throw");
//         assertTrue(rs instanceof SimpleRuleStore, "Returned instance should be SimpleRuleStore");
//         // Verify that the stored context is indeed the exploding mock
//         Field simpleCtx = SimpleRuleStore.class.getDeclaredField("context");
//         simpleCtx.setAccessible(true);
//         Object stored = simpleCtx.get(rs);
//         assertSame(explodingContext, stored, "SimpleRuleStore should hold the exact Context instance supplied");
//     }

//     @Override
//     public void setContext(Context context) {
//         // The original Logback implementation forbids resetting the context.
//         // For the purpose of these tests we allow it – the configurator may
//         // replace the context after a RuleStore has already been created.
//         this.context = context;
//     }

//     @Override
//     public Context getContext() {
//         return this.context;
//     }

    // -----------------------------------------------------------------
//     @Override
//     public void addError(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         // no‑op
//     }
}