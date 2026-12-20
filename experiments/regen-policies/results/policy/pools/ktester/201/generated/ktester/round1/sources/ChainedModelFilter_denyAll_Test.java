package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_denyAll_Test {

    private ChainedModelFilter chainedModelFilter;

    @Mock
    private Model // a dummy model used for the decide() call
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        chainedModelFilter = new ChainedModelFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        chainedModelFilter = null;
    }

    @Test
    void denyAllShouldAddDenyAllFilterAndReturnSelf() {
        // given
        // (chainedModelFilter already created in @BeforeEach)
        // when
        ChainedModelFilter returned = chainedModelFilter.denyAll();
        // then
        assertSame(chainedModelFilter, returned, "denyAll should return the same ChainedModelFilter instance for fluent usage");
        // and when we ask the filter chain to decide on any model, it must deny it
        FilterReply reply = chainedModelFilter.decide(mockModel);
        // then
        assertEquals(FilterReply.DENY, reply, "After denyAll, the filter chain should deny every model");
    }

    /**
     * Helper that uses reflection to obtain the private {@code modelFilters} list.
     */
    @SuppressWarnings("unchecked")
    private List<ModelFilter> getModelFiltersList() throws Exception {
        Field field = ChainedModelFilter.class.getDeclaredField("modelFilters");
        field.setAccessible(true);
        return (List<ModelFilter>) field.get(chainedModelFilter);
    }

    /* -------------------------------------------------------------
     *  Test group: testDenyAllAddsFilter
     * ------------------------------------------------------------- */
    @Test
    void testDenyAllAddsFilter() throws Exception {
        // when
        chainedModelFilter.denyAll();
        // then
        List<ModelFilter> filters = getModelFiltersList();
        assertEquals(1, filters.size(), "Calling denyAll() on a fresh filter must add exactly one filter");
        assertTrue(filters.get(0) instanceof DenyAllModelFilter, "The added filter must be an instance of DenyAllModelFilter");
    }

    /* -------------------------------------------------------------
     *  Test group: testDenyAllReturnsSameInstance
     * ------------------------------------------------------------- */
    @Test
    void testDenyAllReturnsSameInstance() {
        // when
        ChainedModelFilter returned = chainedModelFilter.denyAll();
        // then
        assertSame(chainedModelFilter, returned, "denyAll should return the same ChainedModelFilter instance for fluent usage");
    }

    /* -------------------------------------------------------------
     *  Test group: testDenyAllEffectOnDecide
     * ------------------------------------------------------------- */
    @Test
    void testDenyAllEffectOnDecide() {
        // given
        chainedModelFilter.denyAll();
        // when
        FilterReply reply = chainedModelFilter.decide(mockModel);
        // then
        assertEquals(FilterReply.DENY, reply, "After denyAll(), decide(Model) must return FilterReply.DENY for any model");
    }

    /* -------------------------------------------------------------
     *  Test group: testMultipleDenyAllCalls
     * ------------------------------------------------------------- */
    @Test
    void testMultipleDenyAllCalls() throws Exception {
        // when
        chainedModelFilter.denyAll();
        chainedModelFilter.denyAll();
        // then
        List<ModelFilter> filters = getModelFiltersList();
        assertEquals(2, filters.size(), "Two calls to denyAll() should result in two entries in the filter list");
        assertTrue(filters.get(0) instanceof DenyAllModelFilter, "First entry must be a DenyAllModelFilter");
        assertTrue(filters.get(1) instanceof DenyAllModelFilter, "Second entry must also be a DenyAllModelFilter");
    }
}
