package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_allowAll_Test {

    private ChainedModelFilter filter;

    /**
     * Simple {@link Model} implementation used only for the tests.
     */
    static class TestModel extends Model {
        // No behaviour required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        filter = new ChainedModelFilter();
    }

    @Test
    void allowAllAddsAllowAllFilterAndReturnsSelf() {
        // given: a newly created ChainedModelFilter with an empty filter list
        assertTrue(filter.modelFilters.isEmpty(), "filter list should be empty before allowAll");
        // when: allowAll is invoked
        ChainedModelFilter returned = filter.allowAll();
        // then: the method returns the same instance (fluent API)
        assertSame(filter, returned, "allowAll should return the same ChainedModelFilter instance");
        // and: exactly one filter has been added
        assertEquals(1, filter.modelFilters.size(), "filter list should contain exactly one element after allowAll");
        // and: the added filter is an instance of AllowAllModelFilter
        assertTrue(filter.modelFilters.get(0) instanceof AllowAllModelFilter, "the added filter should be an AllowAllModelFilter");
    }

    /**
     * -----------------------------------------------------------------------
     *  Multiple allowAll() calls – list grows, order preserved
     *  --------------------------------------------------------------------
     */
    @Test
    void allowAllAddsSecondAllowAllFilter() {
        // first
        filter.allowAll();
        // second
        filter.allowAll();
        assertEquals(2, filter.modelFilters.size(), "filter list should contain two elements after two allowAll calls");
        assertTrue(filter.modelFilters.get(0) instanceof AllowAllModelFilter, "first element should be AllowAllModelFilter");
        assertTrue(filter.modelFilters.get(1) instanceof AllowAllModelFilter, "second element should be AllowAllModelFilter");
    }

    /**
     * -----------------------------------------------------------------------
     *  allowAll after a manually added custom filter
     *  --------------------------------------------------------------------
     */
    @Test
    void allowAllKeepsExistingFiltersAndAppends() {
        // arrange: add a dummy filter directly
        ModelFilter dummy = new ModelFilter() {

            @Override
            public FilterReply decide(Model model) {
                return FilterReply.NEUTRAL;
            }
        };
        filter.modelFilters.add(dummy);
        int previousSize = filter.modelFilters.size();
        // act
        filter.allowAll();
        // assert
        assertEquals(previousSize + 1, filter.modelFilters.size(), "size should increase by one");
        assertSame(dummy, filter.modelFilters.get(0), "the original dummy filter must stay at index 0");
        assertTrue(filter.modelFilters.get(1) instanceof AllowAllModelFilter, "the newly added filter must be an AllowAllModelFilter");
    }

    /**
     * -----------------------------------------------------------------------
     *  allowAll after allow(Class)
     *  --------------------------------------------------------------------
     */
    @Test
    void allowAllAfterAllowClassPreservesOrder() {
        // adds AllowModelFilter
        filter.allow(TestModel.class);
        // adds AllowAllModelFilter
        filter.allowAll();
        assertEquals(2, filter.modelFilters.size(), "filter list should contain two elements");
        assertTrue(filter.modelFilters.get(0) instanceof AllowModelFilter, "first element should be AllowModelFilter");
        assertTrue(filter.modelFilters.get(1) instanceof AllowAllModelFilter, "second element should be AllowAllModelFilter");
    }

    /**
     * -----------------------------------------------------------------------
     *  allowAll after deny(Class)
     *  --------------------------------------------------------------------
     */
    @Test
    void allowAllAfterDenyClassPreservesOrder() {
        // adds DenyModelFilter
        filter.deny(TestModel.class);
        // adds AllowAllModelFilter
        filter.allowAll();
        assertEquals(2, filter.modelFilters.size(), "filter list should contain two elements");
        assertTrue(filter.modelFilters.get(0) instanceof DenyModelFilter, "first element should be DenyModelFilter");
        assertTrue(filter.modelFilters.get(1) instanceof AllowAllModelFilter, "second element should be AllowAllModelFilter");
    }

    /**
     * -----------------------------------------------------------------------
     *  allowAll after denyAll()
     *  --------------------------------------------------------------------
     */
    @Test
    void allowAllAfterDenyAllPreservesOrder() {
        // adds DenyAllModelFilter
        filter.denyAll();
        filter.allowAll();
        assertEquals(2, filter.modelFilters.size(), "filter list should contain two elements");
        assertTrue(filter.modelFilters.get(0) instanceof DenyAllModelFilter, "first element should be DenyAllModelFilter");
        assertTrue(filter.modelFilters.get(1) instanceof AllowAllModelFilter, "second element should be AllowAllModelFilter");
    }
}
