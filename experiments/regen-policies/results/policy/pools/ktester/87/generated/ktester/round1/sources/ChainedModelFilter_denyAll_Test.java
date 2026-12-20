package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class ChainedModelFilter_denyAll_Test {

    private ChainedModelFilter filter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        filter = new ChainedModelFilter();
    }

    @Test
    void denyAllAddsDenyAllModelFilterAndReturnsSelf() {
        // Given – a fresh ChainedModelFilter (already created in @BeforeEach)
        // When – invoke the method under test
        ChainedModelFilter returned = filter.denyAll();
        // Then – 1. the same instance is returned
        assertSame(filter, returned, "denyAll() should return the same ChainedModelFilter instance to allow method chaining");
        // Then – 2. exactly one filter has been added to the internal list
        // package‑private visibility allows direct access
        List<ModelFilter> internalList = filter.modelFilters;
        assertEquals(1, internalList.size(), "modelFilters should contain exactly one filter after denyAll()");
        // Then – 3. the added filter is a DenyAllModelFilter
        ModelFilter addedFilter = internalList.get(0);
        assertTrue(addedFilter instanceof DenyAllModelFilter, "The filter added by denyAll() should be an instance of DenyAllModelFilter");
    }
}
