import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ChainedModelFilter;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_getPhaseTwoFilter_Test {

//     private DefaultProcessor processor;

    private Context mockContext;

//     private ModelInterpretationContext mic;

    /**
     * No extra behaviour needed for the test – a simple subclass of the filter.
     */
    class CustomFilter extends ChainedModelFilter {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a Mockito mock for Context (no behaviour required)
        mockContext = Mockito.mock(Context.class);
        // Build a real ModelInterpretationContext using the mocked Context
//         mic = new ModelInterpretationContext(mockContext);
        // Instantiate the class under test
//         processor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    void getPhaseTwoFilter_shouldReturnNonNullFilter() {
        // when
        ChainedModelFilter filter = processor.getPhaseTwoFilter();
        // then
        assertNotNull(filter, "Phase‑two filter must not be null");
    }

    @Test
    void getPhaseTwoFilter_multipleCalls_shouldReturnSameInstance() {
        // when
        ChainedModelFilter firstCall = processor.getPhaseTwoFilter();
        ChainedModelFilter secondCall = processor.getPhaseTwoFilter();
        // then
        assertSame(firstCall, secondCall, "Multiple invocations must return the same filter instance");
    }

    @Test
    void getPhaseTwoFilter_returnedInstanceIsModifiableThroughFilterApi() {
        // given
        ChainedModelFilter filter = processor.getPhaseTwoFilter();
        // when – invoke a public method of the filter (allowAll) to ensure the
        // returned object is a functional ChainedModelFilter.
        filter.allowAll();
        // then – retrieve the filter again and verify it is still the same instance
        ChainedModelFilter afterCall = processor.getPhaseTwoFilter();
        assertSame(filter, afterCall, "The filter instance should remain unchanged after modification");
    }

    /**
     * After replacing the private field {@code phaseTwoFilter} via reflection
     * with a custom subclass, {@code getPhaseTwoFilter()} must return that
     * custom instance.
     */
//     @Test
//     void getPhaseTwoFilter_reflectionReplaceWithCustomSubclass_returnsCustomInstance() throws Exception {
//         Field field = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
//         field.setAccessible(true);
//         CustomFilter custom = new CustomFilter();
//         field.set(processor, custom);
//         // Verify that the getter now returns the custom instance.
//         ChainedModelFilter result = processor.getPhaseTwoFilter();
//         assertSame(custom, result, "Getter should return the custom filter instance injected via reflection");
//         assertTrue(result instanceof CustomFilter, "Returned instance must be of type CustomFilter");
//     }

    /**
     * The phase‑two filter must be a distinct object from the phase‑one filter.
     */
    @Test
    void getPhaseTwoFilter_isDistinctFromPhaseOneFilter() {
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();
        assertNotNull(phaseOne, "Phase‑one filter should not be null");
        assertNotNull(phaseTwo, "Phase‑two filter should not be null");
        assertNotSame(phaseOne, phaseTwo, "Phase‑two filter must be a different instance than phase‑one filter");
    }

    /**
     * Two separate {@link DefaultProcessor} instances must each own their own
     * {@code phaseTwoFilter} objects.
     */
    @Test
    void getPhaseTwoFilter_distinctInstancesPerProcessor() {
        // First processor (already created in @BeforeEach)
        ChainedModelFilter filter1 = processor.getPhaseTwoFilter();
        // Second processor with its own Context and MIC.
        Context anotherMockContext = Mockito.mock(Context.class);
//         ModelInterpretationContext anotherMic = new ModelInterpretationContext(anotherMockContext);
//         DefaultProcessor anotherProcessor = new DefaultProcessor(anotherMockContext, anotherMic);
        ChainedModelFilter filter2 = anotherProcessor.getPhaseTwoFilter();
        assertNotSame(filter1, filter2, "Each DefaultProcessor must have its own phase‑two filter instance");
    }

    /**
     * If the private {@code phaseTwoFilter} field is set to {@code null}
     * via reflection, the getter should return {@code null}.
     */
//     @Test
//     void getPhaseTwoFilter_nullFieldHandling_returnsNull() throws Exception {
//         // Set the field to null.
//         Field field = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
//         field.setAccessible(true);
//         field.set(processor, null);
//         // The getter now returns null.
//         assertNull(processor.getPhaseTwoFilter(), "Getter should return null after the internal field has been set to null");
//     }

    /**
     * The reference returned by {@code getPhaseTwoFilter()} must stay the same
     * before and after invoking {@code process(...)}.
     */
    @Test
    void getPhaseTwoFilter_unchangedAfterProcessInvocation() {
        // Obtain the filter before processing.
        ChainedModelFilter before = processor.getPhaseTwoFilter();
        // Stub a minimal Model – we only need a mock because the test does not
        // verify processing logic.
        Model mockModel = Mockito.mock(Model.class);
        processor.process(mockModel);
        // Obtain the filter again and compare references.
        ChainedModelFilter after = processor.getPhaseTwoFilter();
        assertSame(before, after, "Phase‑two filter reference must remain unchanged after process()");
    }

    /**
     * For a freshly created {@code DefaultProcessor}, the runtime class of
     * the returned filter must be exactly {@link ChainedModelFilter}, not a
     * subclass.
     */
    @Test
    void getPhaseTwoFilter_exactRuntimeTypeWhenNotReplaced() {
        ChainedModelFilter filter = processor.getPhaseTwoFilter();
        assertEquals(ChainedModelFilter.class, filter.getClass(), "Default phase‑two filter must be an instance of exactly ChainedModelFilter");
    }
}