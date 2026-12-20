package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ContextAware;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_performCheck_Test {

    @Mock
    Context // mock of the Logback Context
    mockContext;

    // instance under test
    TestConfigurator configurator;

    /**
     * Minimal concrete subclass – required because {@code JoranConfiguratorBase}
     * is abstract.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        TestConfigurator(Context ctx) {
            // {@code context} is a protected field in GenericXMLConfigurator
            this.context = ctx;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for this test suite
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for this test suite
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test suite
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not required for the performed tests
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test suite
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the configurator with a mock Context before each test
        configurator = new TestConfigurator(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests
        clearInvocations(mockContext);
    }

    /**
     * Verifies that when the provided {@link SanityChecker} also implements
     * {@link ch.qos.logback.core.spi.ContextAware}, the configurator sets the
     * context before invoking {@code check(...)}.
     */
    @Test
    void performCheck_callsSetContextAndCheck_whenCheckerIsContextAware() {
        // GIVEN
        // a mock SanityChecker that also implements ContextAware
        SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ch.qos.logback.core.spi.ContextAware.class));
        Model model = mock(Model.class);
        // WHEN
        configurator.performCheck(checker, model);
        // THEN
        // verify that setContext was called with the configurator's context
        verify((ch.qos.logback.core.spi.ContextAware) checker).setContext(mockContext);
        // verify that check(model) was invoked
        verify(checker).check(model);
    }

    /**
     * Verifies that when the {@link SanityChecker} does **not** implement
     * {@link ch.qos.logback.core.spi.ContextAware}, only {@code check(...)} is
     * invoked and no attempt to set a context is made.
     */
    @Test
    void performCheck_callsOnlyCheck_whenCheckerIsNotContextAware() {
        // GIVEN: a plain SanityChecker mock (no ContextAware)
        SanityChecker checker = mock(SanityChecker.class);
        Model model = mock(Model.class);
        // WHEN
        configurator.performCheck(checker, model);
        // THEN: no interaction with the mock Context (i.e. no setContext call)
        verifyNoInteractions(mockContext);
        // check(...) must be invoked exactly once
        verify(checker, times(1)).check(model);
    }

    /**
     * Passing a {@code null} {@link SanityChecker} should result in a
     * {@link NullPointerException} because the method unconditionally calls
     * {@code sc.check(model)} after the instanceof test.
     */
    @Test
    void performCheck_throwsNPE_whenCheckerIsNull() {
        // GIVEN
        SanityChecker nullChecker = null;
        Model model = mock(Model.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.performCheck(nullChecker, model), "Expected NPE because the checker argument is null");
    }

    /**
     * The method should forward a {@code null} model to the checker without
     * special handling. The checker mock is verified to receive a {@code null}
     * argument.
     */
    @Test
    void performCheck_forwardsNullModel_toChecker() {
        // GIVEN
        SanityChecker checker = mock(SanityChecker.class);
        Model nullModel = null;
        // WHEN
        configurator.performCheck(checker, nullModel);
        // THEN
        verify(checker, times(1)).check(nullModel);
    }

    /**
     * If the configurator's internal {@code context} field is {@code null}
     * and the supplied checker implements {@link ContextAware}, the call to
     * {@code setContext(null)} is expected to throw a {@link NullPointerException},
     * which must propagate to the caller.
     *
     * <p>We use reflection to set the protected {@code context} field to {@code null}
     * for this specific test case.
     */
    @Test
    void performCheck_propagatesNPE_whenContextIsNull_andCheckerIsContextAware() throws Exception {
        // GIVEN: set configurator.context = null via reflection
        Field ctxField = JoranConfiguratorBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(configurator, null);
        // Mock checker that implements both interfaces
        SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        // Configure the mock to throw NPE when setContext(null) is called
        doThrow(new NullPointerException("context is null")).when((ContextAware) checker).setContext(isNull());
        Model model = mock(Model.class);
        // WHEN / THEN: the NPE from setContext should bubble up
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> configurator.performCheck(checker, model), "Expected NPE from setContext when configurator's context is null");
        assertEquals("context is null", thrown.getMessage());
    }
}
