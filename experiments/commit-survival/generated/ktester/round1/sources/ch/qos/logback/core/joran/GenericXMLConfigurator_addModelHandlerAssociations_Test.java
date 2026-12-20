package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// enables non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GenericXMLConfigurator_addModelHandlerAssociations_Test {

    /**
     * Concrete configurator used for exercising the protected method.
     */
    private TestConfigurator configurator;

    /**
     * Mocked Logback {@link Context}.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked {@link ModelInterpretationContext} – supplied to {@link DefaultProcessor}.
     */
    @Mock
    private ModelInterpretationContext mockMic;

    /**
     * Mocked {@link DefaultProcessor} – the object under test in the “given” phase.
     */
    @Mock
    private DefaultProcessor mockProcessor;

    /**
     * Mocked {@link Model} – not used directly but required for building the processor.
     */
    @Mock
    private Model mockModel;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}.
     *
     * <p>All abstract methods are implemented as no‑ops because they are irrelevant for
     * the current test scenario.</p>
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        TestConfigurator(Context context) {
            // The base class {@code ContextAwareBase} expects a context to be set.
            setContext(context);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for test purposes.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for test purposes.
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // No‑op for test purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete configurator with the mocked context.
        configurator = new TestConfigurator(mockContext);
        // The configurator creates its own ModelInterpretationContext internally.
        // For the purpose of this test we replace it with the mock so that we
        // can verify interactions without relying on the real implementation.
        configurator.modelInterpretationContext = mockMic;
        // NOTE: We deliberately do NOT replace the @Mock field {@code mockProcessor}
        // with a real instance. Keeping it as a Mockito mock allows the verification
        // calls (e.g., {@code verifyNoInteractions}) to work correctly.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(mockContext, mockMic, mockProcessor, mockModel);
    }

    /**
     * Provides the different {@link DefaultProcessor} instances (or {@code null})
     * required for the test scenarios described in the JSON test case definition.
     *
     * <ul>
     *   <li>Real {@code DefaultProcessor} built with the mocked context/MIC.</li>
     *   <li>{@code null} argument.</li>
     *   <li>Anonymous subclass that throws if any method (e.g. {@code toString}) is called.</li>
     *   <li>Mockito mock – we verify that it receives zero interactions.</li>
     * </ul>
     */
    Stream<Arguments> processorProvider() {
        // 1. Real processor using the same mocks that the configurator holds.
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mockMic);
        // 2. Null processor – simply {@code null}.
        // 3. Subclass that would throw an exception if its methods are invoked.
        DefaultProcessor throwingProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            public String toString() {
                throw new RuntimeException("should not be called");
            }
        };
        // 4. Mockito mock – we will verify that no interaction occurs.
        DefaultProcessor mockProcessorArg = mock(DefaultProcessor.class);
        return Stream.of(Arguments.of(realProcessor, "real DefaultProcessor"), Arguments.of(null, "null processor"), Arguments.of(throwingProcessor, "throwing subclass of DefaultProcessor"), Arguments.of(mockProcessorArg, "Mockito mock DefaultProcessor"));
    }

    @Test
    void addModelHandlerAssociations_shouldExecuteWithoutException() {
        // GIVEN – a configurator and a processor (already prepared in @BeforeEach)
        // No additional stubbing is required because the method under test does not
        // return a value nor is its contract defined in the provided snippet.
        // WHEN
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(mockProcessor));
        // THEN
        // As the method body is currently empty, the only verification we can perform
        // is that no unexpected interactions occurred with the mocks.
        verifyNoInteractions(mockContext, mockMic, mockProcessor, mockModel);
    }

    /**
     * Executes {@link GenericXMLConfigurator#addModelHandlerAssociations(DefaultProcessor)}
     * with each of the supplied processors and asserts that:
     * <ul>
     *   <li>No exception is thrown.</li>
     *   <li>The configurator's {@link Context} and {@link ModelInterpretationContext}
     *       remain untouched.</li>
     *   <li>If the supplied processor is a Mockito mock, it also receives zero
     *       interactions.</li>
     * </ul>
     *
     * @param processor   the {@link DefaultProcessor} (or {@code null}) to pass
     * @param description textual description used only for the test name
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("processorProvider")
    void addModelHandlerAssociations_variousInputs_shouldNotThrowAndHaveNoInteractions(DefaultProcessor processor, String description) {
        // WHEN – invoke the method under test
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor), () -> "Method threw an exception for input: " + description);
        // THEN – verify that the configurator did not interact with its context or MIC
        verifyNoInteractions(mockContext, mockMic);
        // If the processor itself is a Mockito mock, verify that it also received no calls.
        if (processor != null && mockingDetails(processor).isMock()) {
            verifyNoInteractions(processor);
        }
    }
}
