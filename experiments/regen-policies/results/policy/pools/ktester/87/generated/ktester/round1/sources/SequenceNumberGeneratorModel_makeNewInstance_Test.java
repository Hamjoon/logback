package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;

class SequenceNumberGeneratorModel_makeNewInstance_Test {

    private SequenceNumberGeneratorModel sourceModel;

    /**
     * A test‑only subclass that makes the protected method public.
     * This mimics a scenario where a concrete subclass wants to expose the
     * factory method to callers.
     */
    static class PublicWrapper extends SequenceNumberGeneratorModel {

        @Override
        public SequenceNumberGeneratorModel makeNewInstance() {
            // delegate to the original protected implementation
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        sourceModel = new SequenceNumberGeneratorModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection.
        sourceModel = null;
    }

    @Test
    void makeNewInstance_returnsNewSequenceNumberGeneratorModel() {
        // GIVEN: a source SequenceNumberGeneratorModel (already created in @BeforeEach)
        // WHEN: invoking the protected makeNewInstance() method
        SequenceNumberGeneratorModel newInstance = sourceModel.makeNewInstance();
        // THEN: a new, non‑null instance of the same concrete class is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(sourceModel, newInstance, "makeNewInstance() should return a different instance than the source");
        assertEquals(SequenceNumberGeneratorModel.class, newInstance.getClass(), "Returned instance should be of type SequenceNumberGeneratorModel");
    }

    /**
     * Verify that two successive calls produce two distinct objects.
     */
    @Test
    void makeNewInstance_twoCallsProduceDistinctObjects() {
        // WHEN
        SequenceNumberGeneratorModel first = sourceModel.makeNewInstance();
        SequenceNumberGeneratorModel second = sourceModel.makeNewInstance();
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call must create a fresh instance");
    }

    /**
     * Use reflection to invoke the protected method. This demonstrates that the
     * method can be accessed from outside the class hierarchy when accessibility
     * is overridden.
     */
    @Test
    void makeNewInstance_reflectionInvocationReturnsNonNullInstance() throws Exception {
        // GIVEN
        Method method = SequenceNumberGeneratorModel.class.getDeclaredMethod("makeNewInstance");
        // bypass protected visibility
        method.setAccessible(true);
        // WHEN
        Object result = method.invoke(sourceModel);
        // THEN
        assertNotNull(result, "Reflective call should not return null");
        assertTrue(result instanceof SequenceNumberGeneratorModel, "Result should be an instance of SequenceNumberGeneratorModel");
        assertNotSame(sourceModel, result, "Reflective call should produce a distinct instance");
    }

    @Test
    void makeNewInstance_publicWrapperReturnsNewInstance() {
        // GIVEN
        PublicWrapper wrapper = new PublicWrapper();
        // WHEN
        SequenceNumberGeneratorModel newInstance = wrapper.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "Public wrapper should return a non‑null instance");
        assertNotSame(wrapper, newInstance, "Public wrapper should return a distinct instance");
        assertEquals(SequenceNumberGeneratorModel.class, newInstance.getClass(), "Returned instance should be of the concrete type");
    }

    /**
     * Parameterized test that calls makeNewInstance() repeatedly (controlled by the
     * supplied count) and asserts each result is a fresh object.
     *
     * This demonstrates that the method does not cache instances even under
     * rapid successive invocations.
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void makeNewInstance_multipleInvocationsProduceDistinctObjects(int repetitions) {
        SequenceNumberGeneratorModel previous = null;
        for (int i = 0; i < repetitions; i++) {
            SequenceNumberGeneratorModel current = sourceModel.makeNewInstance();
            assertNotNull(current, "Invocation " + i + " returned null");
            if (previous != null) {
                assertNotSame(previous, current, "Invocation " + i + " should not reuse previous instance");
            }
            previous = current;
        }
    }
}
