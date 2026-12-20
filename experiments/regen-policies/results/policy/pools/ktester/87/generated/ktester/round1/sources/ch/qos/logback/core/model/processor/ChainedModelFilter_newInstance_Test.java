package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_newInstance_Test {

    /**
     * Verify that {@code ChainedModelFilter.newInstance()} creates a fresh,
     * non‑null instance whose internal filter list is initially empty.
     */
    @Test
    void newInstance_createsEmptyFilter() {
        // given – nothing (the method is static)
        // when
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // then
        assertNotNull(filter, "newInstance() should not return null");
        assertTrue(filter instanceof ChainedModelFilter, "newInstance() should return an instance of ChainedModelFilter");
        // The internal list of model filters is package‑private; we can inspect it directly
        // because this test resides in the same package.
        assertEquals(0, filter.modelFilters.size(), "A newly created ChainedModelFilter should contain no delegated filters");
    }

    /**
     * Additional sanity check: the instance returned by {@code newInstance()}
     * should be independent from any other instance.
     */
    @Test
    void newInstance_returnsDistinctObjects() {
        // when
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        // then
        assertNotSame(first, second, "Each call to newInstance() should produce a distinct object");
        assertEquals(0, first.modelFilters.size(), "First instance should start with an empty filter list");
        assertEquals(0, second.modelFilters.size(), "Second instance should start with an empty filter list");
    }

    /**
     * Confirm that the instance returned by {@code newInstance()} does not share mutable
     * state (the {@code modelFilters} list) with any other instance.
     *
     * <p>The test mutates the first instance via {@code allow(...)} and checks that the
     * second instance remains untouched.</p>
     */
    @Test
    void newInstance_independentStateAfterAllow() {
        // given: two independent instances
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        // when: we add a filter to the first instance.
        // We use a Mockito mock of Model to obtain a concrete Class object.
        @SuppressWarnings("unchecked")
        Class<? extends Model> dummyModelClass = (Class<? extends Model>) Mockito.mock(Model.class).getClass();
        first.allow(dummyModelClass);
        // then: the first instance should contain exactly one delegated filter,
        // while the second instance must still have an empty list.
        assertEquals(1, first.modelFilters.size(), "First instance should contain one filter after allow()");
        assertEquals(0, second.modelFilters.size(), "Second instance should remain empty and not share state with the first");
    }
}