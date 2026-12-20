package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * <p>
 * The {@code SiftProcessor} class is a very thin wrapper around {@link DefaultProcessor}
 * that only forwards the {@link ModelInterpretationContext} to the super‑class constructor
 * and exposes it via a package‑private accessor.
 * The tests therefore focus on:
 * <ul>
 *   <li>Successful construction with a {@code null} {@link Context} (allowed by the API).</li>
 *   <li>The accessor {@code getModelInterpretationContext()} returns the exact instance supplied
 *       to the constructor.</li>
 *   <li>The {@link ContextAwareBase#getContext()} value inside the processor matches the
 *       {@code Context} held by the supplied {@code ModelInterpretationContext}.</li>
 *   <li>Basic type relationships (instanceof checks).</li>
 *   <li>Idempotence of the accessor – repeated calls return the same object.</li>
 * </ul>
 * No external mocking frameworks are used; only real objects created through the public
 * constructors that appear in the supplied signatures.
 * </p>
 */
public class SiftProcessorTest {

    /**
     * Helper that creates a {@link ModelInterpretationContext} with a {@code null}
     * {@link Context}. The Logback API permits a {@code null} context, which is
     * sufficient for the behaviour we want to verify in this test suite.
     *
     * @return a new {@code ModelInterpretationContext} whose {@code getContext()}
     *         returns {@code null}.
     */
    private ModelInterpretationContext createMicWithNullContext() {
        // The constructor signature `ModelInterpretationContext(Context context)` is
        // part of the allowed API. Passing {@code null} is legal and keeps the test
        // independent from any concrete {@link Context} implementation.
        return new ModelInterpretationContext((Context) null);
    }

    @Test
    public void testConstructorDoesNotThrowAndCreatesInstance() {
        ModelInterpretationContext mic = createMicWithNullContext();

        // The constructor of SiftProcessor simply forwards the arguments to the
        // super‑class. It must not throw when the context is null.
        SiftProcessor<String> processor = new SiftProcessor<>(null, mic);

        assertNotNull("Processor instance should be created", processor);
    }

    @Test
    public void testGetModelInterpretationContextReturnsSameInstance() {
        ModelInterpretationContext mic = createMicWithNullContext();
        SiftProcessor<Integer> processor = new SiftProcessor<>(null, mic);

        // The accessor is package‑private, therefore the test class (in the same
        // package) can call it directly.
        ModelInterpretationContext returnedMic = processor.getModelInterpretationContext();

        // Verify identity (not just equality) – the processor must keep the exact
        // reference that was supplied.
        assertSame("getModelInterpretationContext should return the original MIC",
                mic, returnedMic);
    }

    @Test
    public void testGetContextMatchesMicContext() {
        ModelInterpretationContext mic = createMicWithNullContext();
        // mic.getContext() is expected to be null because we constructed it that way.
        assertNull("MIC's context should be null for this test", mic.getContext());

        SiftProcessor<Object> processor = new SiftProcessor<>(null, mic);

        // The super‑class (ContextAwareBase) stores the context passed to its
        // constructor. SiftProcessor forwards mic.getContext() (null) to the super‑class.
        Context storedContext = processor.getContext();

        assertSame("Processor's stored context must be the same as mic.getContext()",
                mic.getContext(), storedContext);
    }

    @Test
    public void testProcessorIsInstanceOfDefaultProcessor() {
        ModelInterpretationContext mic = createMicWithNullContext();
        SiftProcessor<Long> processor = new SiftProcessor<>(null, mic);

        // Verify the inheritance hierarchy.
        assertTrue("SiftProcessor should be an instance of DefaultProcessor",
                processor instanceof DefaultProcessor);
    }

    @Test
    public void testGetModelInterpretationContextIdempotent() {
        ModelInterpretationContext mic = createMicWithNullContext();
        SiftProcessor<Double> processor = new SiftProcessor<>(null, mic);

        // Call the accessor multiple times and ensure the same reference is returned each time.
        ModelInterpretationContext firstCall = processor.getModelInterpretationContext();
        ModelInterpretationContext secondCall = processor.getModelInterpretationContext();
        ModelInterpretationContext thirdCall = processor.getModelInterpretationContext();

        assertSame(firstCall, secondCall);
        assertSame(secondCall, thirdCall);
    }
}
