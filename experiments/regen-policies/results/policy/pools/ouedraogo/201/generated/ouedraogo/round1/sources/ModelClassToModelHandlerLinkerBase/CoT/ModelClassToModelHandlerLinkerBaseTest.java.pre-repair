package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour (null checks)</li>
 *   <li>Public {@code link(..)} method – normal execution and null argument handling</li>
 *   <li>Protected {@code sealModelFilters(..)} method – exercised via a test‑specific subclass</li>
 *   <li>Edge‑case / exception scenarios identified from the source code</li>
 * </ul>
 *
 * All tests use real Logback core classes – no mocking or subclassing of library
 * abstract types is performed, in accordance with the task requirements.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Helper subclass that makes the protected {@code sealModelFilters}
     * method visible for testing.
     */
    private static class TestableLinker extends ModelClassToModelHandlerLinkerBase {
        TestableLinker(Context context) {
            super(context);
        }

        void invokeSealModelFilters(DefaultProcessor processor) {
            sealModelFilters(processor);
        }
    }

    /**
     * Creates a minimal, functional {@link DefaultProcessor} instance
     * required for the tests.  The constructor of {@code DefaultProcessor}
     * needs a {@link Context} and a {@link ModelInterpretationContext};
     * both are created using their concrete implementations from the
     * Logback core library.
     */
    private DefaultProcessor createProcessor(Context context) {
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        return new DefaultProcessor(context, mic);
    }

    /**
     * -----------------------------------------------------------------
     * 1.  Constructor tests
     * -----------------------------------------------------------------
     */

    @Test
    public void constructor_WithNonNullContext_ShouldCreateInstance() {
        Context ctx = new ContextBase();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        assertNotNull("Linker instance must not be null", linker);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_WithNullContext_ShouldThrowNPE() {
        new ModelClassToModelHandlerLinkerBase(null);
    }

    /**
     * -----------------------------------------------------------------
     * 2.  link(DefaultProcessor) tests – normal flow
     * -----------------------------------------------------------------
     */

    @Test
    public void link_WithValidProcessor_ShouldRegisterAllHandlersWithoutException() {
        Context ctx = new ContextBase();
        DefaultProcessor processor = createProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // the method does not return a value – we verify that it completes
        // without throwing and that the internal filters are still reachable.
        linker.link(processor);

        // basic sanity checks – the phase filters must be non‑null after linking
        assertNotNull("Phase‑one filter must be present after linking", processor.getPhaseOneFilter());
        assertNotNull("Phase‑two filter must be present after linking", processor.getPhaseTwoFilter());
    }

    @Test(expected = NullPointerException.class)
    public void link_WithNullProcessor_ShouldThrowNPE() {
        Context ctx = new ContextBase();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        linker.link(null);
    }

    /**
     * -----------------------------------------------------------------
     * 3.  sealModelFilters(DefaultProcessor) tests – edge cases
     * -----------------------------------------------------------------
     *
     * The protected method is exercised through the {@link TestableLinker}
     * subclass.  The method is expected to call {@code denyAll()} on the
     * first‑phase filter and {@code allowAll()} on the second‑phase filter.
     * Since the concrete filter implementation does not expose its internal
     * state, the test verifies the observable side‑effects:
     * <ul>
     *   <li>The filters are not {@code null}</li>
     *   <li>Calling the method twice does not raise an exception</li>
     * </ul>
     */

    @Test
    public void sealModelFilters_ShouldConfigureFiltersCorrectly() {
        Context ctx = new ContextBase();
        DefaultProcessor processor = createProcessor(ctx);
        TestableLinker linker = new TestableLinker(ctx);

        // pre‑condition: filters exist
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();
        assertNotNull("Phase‑one filter must exist before sealing", phaseOne);
        assertNotNull("Phase‑two filter must exist before sealing", phaseTwo);

        // invoke the protected method
        linker.invokeSealModelFilters(processor);

        // post‑condition: filters are still non‑null (the real effect is internal)
        assertNotNull("Phase‑one filter must still exist after sealing", processor.getPhaseOneFilter());
        assertNotNull("Phase‑two filter must still exist after sealing", processor.getPhaseTwoFilter());

        // invoking a second time must be safe (idempotent)
        linker.invokeSealModelFilters(processor);
    }

    @Test(expected = NullPointerException.class)
    public void sealModelFilters_WithNullProcessor_ShouldThrowNPE() {
        Context ctx = new ContextBase();
        TestableLinker linker = new TestableLinker(ctx);
        linker.invokeSealModelFilters(null);
    }

    /**
     * -----------------------------------------------------------------
     * 4.  Edge‑case validation for repeated linking
     * -----------------------------------------------------------------
     *
     * Re‑invoking {@code link(..)} on the same {@link DefaultProcessor}
     * should not cause any runtime exception.  Logback's {@code addHandler}
     * method overwrites an existing entry for the same model class, so the
     * operation is safe.
     */

    @Test
    public void link_CalledMultipleTimes_ShouldRemainStable() {
        Context ctx = new ContextBase();
        DefaultProcessor processor = createProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // first invocation – normal path
        linker.link(processor);

        // second invocation – must not throw
        linker.link(processor);
    }
}
