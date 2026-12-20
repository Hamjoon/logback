package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * The class under test is deliberately tiny – it only forwards the
 * {@link ModelInterpretationContext} supplied to its constructor and
 * inherits all behaviour from {@link DefaultProcessor}.  The tests therefore
 * concentrate on:
 *
 * <ul>
 *   <li>Successful construction with a non‑null {@code ModelInterpretationContext}.</li>
 *   <li>Correct exposure of the supplied {@code ModelInterpretationContext}
 *       via {@link SiftProcessor#getModelInterpretationContext()}.</li>
 *   <li>Inheritance contracts (instanceof checks).</li>
 *   <li>Defensive behaviour when a {@code null} {@code ModelInterpretationContext}
 *       is supplied – the constructor should throw a {@code NullPointerException}
 *       because it dereferences the argument.</li>
 * </ul>
 *
 * No external Logback infrastructure (real {@link Context} implementations,
 * configuration files, etc.) is required – the tests use the public
 * constructors that accept {@code null} for the {@link Context} argument.
 * This is safe because the test never invokes any method that would need a
 * real context.
 */
public class SiftProcessorTest {

    /**
     * Verify that the constructor stores the supplied {@link ModelInterpretationContext}
     * and that {@link #getModelInterpretationContext()} returns exactly the same
     * instance.
     */
    @Test
    public void testConstructorAndGetter() {
        // The ModelInterpretationContext constructor only requires a Context.
        // Passing {@code null} is acceptable for the purpose of these tests
        // because we never call any method that would dereference the context.
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);

        // Create the SiftProcessor. The super‑constructor receives mic.getContext()
        // (which is null) and the mic itself.
        SiftProcessor<String> processor = new SiftProcessor<>(null, mic);

        // The getter must return the exact same object that was supplied.
        assertSame("The ModelInterpretationContext returned by the getter should be the same instance passed to the constructor",
                mic, processor.getModelInterpretationContext());

        // The processor inherits the context from the mic (null in this case).
        assertNull("The context inherited from the mic should be null", processor.getContext());
    }

    /**
     * The constructor dereferences {@code mic.getContext()} and {@code mic}
     * itself. Supplying a {@code null} {@code ModelInterpretationContext} therefore
     * must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullModelInterpretationContextThrows() {
        // Passing null for the ModelInterpretationContext should cause NPE
        // because the super‑constructor attempts to call mic.getContext().
        new SiftProcessor<>(null, null);
    }

    /**
     * Verify the inheritance hierarchy:
     * <ul>
     *   <li>{@code SiftProcessor} extends {@link DefaultProcessor}.</li>
     *   <li>{@code DefaultProcessor} extends {@link ContextAwareBase}.</li>
     * </ul>
     */
    @Test
    public void testInheritance() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        SiftProcessor<Integer> processor = new SiftProcessor<>(null, mic);

        assertTrue("SiftProcessor should be an instance of DefaultProcessor", processor instanceof DefaultProcessor);
        assertTrue("SiftProcessor should be an instance of ContextAwareBase", processor instanceof ContextAwareBase);
    }

    /**
     * Ensure that the {@code getModelInterpretationContext()} method never returns
     * {@code null} when the processor was constructed with a non‑null argument.
     */
    @Test
    public void testGetterNeverReturnsNullForValidConstruction() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        SiftProcessor<Object> processor = new SiftProcessor<>(null, mic);
        assertNotNull("Getter must not return null when constructed with a valid MIC", processor.getModelInterpretationContext());
    }
}
