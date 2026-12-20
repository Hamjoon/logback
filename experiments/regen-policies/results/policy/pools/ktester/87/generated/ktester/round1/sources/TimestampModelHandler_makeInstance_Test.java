package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class TimestampModelHandler_makeInstance_Test {

    @Mock
    Context // mocked dependency for the Context
    mockContext;

    // real instance – it only needs a Context
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields (handled automatically by MockitoExtension,
        // but we keep this call for clarity if the extension configuration changes).
        MockitoAnnotations.openMocks(this);
        // Build a ModelInterpretationContext using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the argument combinations for the valid‑parameter test.
     *
     * @return a stream of {@link Arguments} containing (Context, ModelInterpretationContext) pairs.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideValidParameters() {
        // First case: both parameters non‑null.
        Context ctx1 = mock(Context.class);
        ModelInterpretationContext ic1 = new ModelInterpretationContext(ctx1);
        // Second case: ic is null.
        Context ctx2 = mock(Context.class);
        ModelInterpretationContext ic2 = null;
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(ctx1, ic1), org.junit.jupiter.params.provider.Arguments.of(ctx2, ic2));
    }

    /**
     * Utility method that uses reflection to obtain the {@code context} field from the handler.
     *
     * <p>The field may be declared in {@link TimestampModelHandler} itself or in its superclass
     * {@link ModelHandlerBase}. The method walks the class hierarchy until it finds a field
     * named {@code context}.</p>
     *
     * @param handler the handler instance created by {@code makeInstance}
     * @return the {@link Context} stored inside the handler
     */
    private static Context extractContextFromHandler(ModelHandlerBase handler) {
        Class<?> clazz = handler.getClass();
        while (clazz != null) {
            try {
                Field ctxField = clazz.getDeclaredField("context");
                ctxField.setAccessible(true);
                return (Context) ctxField.get(handler);
            } catch (NoSuchFieldException ignored) {
                // Move up the hierarchy and try again.
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                fail("Unable to access the context field via reflection", e);
                // unreachable
                return null;
            }
        }
        fail("The handler does not contain a field named 'context'");
        // unreachable
        return null;
    }

    @Test
    void shouldCreateTimestampModelHandlerInstance() {
        // given – mockContext and mic are already prepared in @BeforeEach
        // when
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mic);
        // then
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof TimestampModelHandler, "makeInstance should return an instance of TimestampModelHandler");
    }

    /**
     * Parameterized test for the *valid* parameter scenarios described in the JSON test cases.
     *
     * <p>Two cases are exercised:
     * <ol>
     *   <li>Both {@code context} and {@code ic} are non‑null.</li>
     *   <li>{@code ic} is {@code null} while {@code context} is non‑null.</li>
     * </ol>
     *
     * The test asserts that:
     * <ul>
     *   <li>The returned object is not {@code null} and is an instance of {@link TimestampModelHandler}.</li>
     *   <li>The internal {@code context} field of the handler equals the supplied mock context.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] context={0}, ic={1}")
    @MethodSource("provideValidParameters")
    void shouldCreateTimestampModelHandlerInstance_validParameters(Context suppliedContext, ModelInterpretationContext suppliedIc) {
        // when
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(suppliedContext, suppliedIc);
        // then
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof TimestampModelHandler, "makeInstance should return an instance of TimestampModelHandler");
        // Verify that the handler holds the same Context reference that we passed in.
        Context internalContext = extractContextFromHandler(handler);
        assertSame(suppliedContext, internalContext, "The internal context of the handler must be the same instance supplied to makeInstance");
    }

    /**
     * Test that a {@code null} {@link Context} leads to a {@link NullPointerException}.
     *
     * <p>The JSON test suite expects an NPE to be thrown because the constructor of
     * {@link TimestampModelHandler} requires a non‑null context.</p>
     */
    @Test
    void shouldThrowWhenContextIsNull() {
        // given
        Context nullContext = null;
        ModelInterpretationContext anyIc = new ModelInterpretationContext(mock(Context.class));
        // when / then
        assertThrows(NullPointerException.class, () -> TimestampModelHandler.makeInstance(nullContext, anyIc), "makeInstance should throw NullPointerException when context is null");
    }
}
