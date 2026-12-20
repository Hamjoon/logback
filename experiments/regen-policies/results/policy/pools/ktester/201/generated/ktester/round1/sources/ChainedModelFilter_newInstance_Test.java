package ch.qos.logback.core.model.processor;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_newInstance_Test {

    /**
     * Simple dummy implementation of {@link Model} used only for the
     * {@code allow(Class<? extends Model>)} call in the tests.
     */
    private static class DummyModel extends Model {
        // No behaviour needed for the purpose of these tests.
    }

    /**
     * Supplies the descriptions for the parameterized test above.
     */
    static Stream<String> newInstanceExpectationProvider() {
        return Stream.of("non‑null instance of ChainedModelFilter", "instance class is exactly ChainedModelFilter", "internal modelFilters list is empty");
    }

    @Test
    @DisplayName("newInstance() should create a fresh ChainedModelFilter")
    void newInstanceCreatesNewFilter() {
        // when
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // then
        assertNotNull(filter, "newInstance() must not return null");
        assertTrue(filter instanceof ChainedModelFilter, "Returned object should be an instance of ChainedModelFilter");
        // modelFilters has package‑private visibility, so we can access it directly
        assertTrue(filter.modelFilters.isEmpty(), "A newly created ChainedModelFilter must contain an empty list of model filters");
    }

    /**
     * Verifies that two successive calls to {@code newInstance()} return
     * distinct objects (different references).
     */
    @Test
    @DisplayName("Two calls to newInstance() must return distinct objects")
    void twoCallsReturnDistinctObjects() {
        // when
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        // then
        assertNotSame(first, second, "Each call to newInstance() should produce a new object with a different reference");
    }

    /**
     * Confirms that a newly created instance always starts with an empty
     * {@code modelFilters} list, even after another instance has been modified.
     */
    @Test
    @DisplayName("Modifying one instance does not affect a newly created instance")
    void modifyingOneInstanceDoesNotAffectAnother() {
        // given – first instance and we add a filter to it
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        // add a filter
        first.allow(DummyModel.class);
        // when – create a second, fresh instance
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        // then – the second instance must still have an empty filter list
        assertTrue(second.modelFilters.isEmpty(), "A fresh instance must have an empty modelFilters list regardless of modifications to other instances");
    }

    /**
     * Checks that the concrete runtime class of the returned object is
     * exactly {@link ChainedModelFilter} (no subclass or proxy).
     */
    @Test
    @DisplayName("Returned instance class is exactly ChainedModelFilter")
    void instanceClassIsExactlyChainedModelFilter() {
        // when
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // then
        assertEquals(ChainedModelFilter.class, filter.getClass(), "newInstance() should return an object whose class is exactly ChainedModelFilter");
    }

    /**
     * Parameterized test that re‑uses the same assertions for the three
     * expectations that are essentially the same: non‑null, correct type,
     * and empty internal list.
     *
     * The method source supplies a single dummy argument; the test body
     * performs the shared checks.
     */
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("newInstanceExpectationProvider")
    @DisplayName("newInstance() basic expectations (parameterized)")
    void newInstanceBasicExpectations(String description) {
        // when
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // then – common assertions
        assertNotNull(filter, "newInstance() must not return null");
        assertEquals(ChainedModelFilter.class, filter.getClass(), "Returned object must be exactly of type ChainedModelFilter");
        assertTrue(filter.modelFilters.isEmpty(), "Internal modelFilters list must be empty for a fresh instance");
    }
}
