package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_denyAll_Test {

    private ChainedModelFilter filter;

    /**
     * Helper dummy model used for decision tests.
     */
    private static class DummyModel extends Model {
        // No behaviour needed for the current tests.
    }

    private static class SomeModel extends Model {
    }

    private static class OtherModel extends Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filter = new ChainedModelFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC and ensures no accidental reuse.
        filter = null;
    }

    @Test
    void denyAllAddsDenyAllModelFilterAndReturnsSelf() {
        // given – a newly created ChainedModelFilter (already set up in @BeforeEach)
        // when
        ChainedModelFilter returned = filter.denyAll();
        // then
        // the method should return the same instance (fluent API)
        assertSame(filter, returned, "denyAll() should return the same ChainedModelFilter instance");
        // the internal list must contain exactly one filter of type DenyAllModelFilter
        assertEquals(1, filter.modelFilters.size(), "modelFilters should contain exactly one element after denyAll()");
        assertTrue(filter.modelFilters.get(0) instanceof DenyAllModelFilter, "The added filter must be an instance of DenyAllModelFilter");
    }

    @Test
    void denyAllCanBeCalledMultipleTimes() {
        // given – a fresh filter (setup in @BeforeEach)
        // when
        filter.denyAll();
        // second call
        filter.denyAll();
        // then
        // two DenyAllModelFilter instances should be present
        assertEquals(2, filter.modelFilters.size(), "Calling denyAll() twice should add two filters");
        assertTrue(filter.modelFilters.get(0) instanceof DenyAllModelFilter);
        assertTrue(filter.modelFilters.get(1) instanceof DenyAllModelFilter);
    }

    @Test
    @DisplayName("denyAll after other configuration methods still denies everything")
    void denyAllAfterAllowStillDeniesAll() {
        // given: allow a specific type first
        filter.allow(SomeModel.class);
        // when: add a deny‑all filter
        filter.denyAll();
        // then: any model (including the previously allowed one) must be denied
        assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter should override previous allow rule");
        assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter should deny models not previously allowed");
    }

    @Test
    @DisplayName("denyAll followed by allow still results in DENY (deny has precedence)")
    void denyAllThenAllowDoesNotOverrideDeny() {
        // when: deny‑all first, then add an allow rule
        filter.denyAll();
        filter.allow(SomeModel.class);
        // then: decision must stay DENY for any model
        assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "Existing DenyAllModelFilter must keep precedence over later allow");
        assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "Existing DenyAllModelFilter must keep precedence over later allow");
    }

    @Test
    @DisplayName("denyAll followed by allowAll still results in DENY")
    void denyAllThenAllowAllDoesNotOverrideDeny() {
        // when: deny‑all first, then allowAll
        filter.denyAll();
        filter.allowAll();
        // then: decision must stay DENY
        assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter must dominate over subsequent allowAll");
        assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter must dominate over subsequent allowAll");
    }

    @Test
    @DisplayName("denyAll after a specific deny still denies everything")
    void denyAllAfterSpecificDenySupersedes() {
        // given: a type‑specific deny
        filter.deny(SomeModel.class);
        // when: add a global deny‑all filter
        filter.denyAll();
        // then: all models are denied
        assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "Global deny should supersede the specific deny");
        assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "Global deny should affect all model types");
    }

    @Test
    @DisplayName("denyAll does not replace the internal list – size increases by one per call")
    void denyAllAppendsToExistingList() {
        // capture the original list reference
        var originalList = filter.modelFilters;
        // size = 1
        filter.denyAll();
        assertSame(originalList, filter.modelFilters, "The internal list instance must stay the same after denyAll()");
        assertEquals(1, filter.modelFilters.size(), "List size should be 1 after first denyAll()");
        // size = 2
        filter.denyAll();
        assertSame(originalList, filter.modelFilters, "The internal list instance must stay the same after second denyAll()");
        assertEquals(2, filter.modelFilters.size(), "List size should be 2 after second denyAll()");
    }

    @Test
    @DisplayName("decide(null) after denyAll returns DENY without NPE")
    void denyAllHandlesNullModelGracefully() {
        filter.denyAll();
        // The contract of ModelFilter is that a null model should not cause an exception.
        assertDoesNotThrow(() -> {
            FilterReply reply = filter.decide(null);
            assertEquals(FilterReply.DENY, reply, "When a null model is passed, denyAll should still return DENY");
        });
    }

    @Test
    @DisplayName("DenyAllModelFilter blocks subsequent filters regardless of position")
    void denyAllBlocksSubsequentFilters() {
        // Build a chain: allow(SomeModel) -> denyAll() -> allow(OtherModel)
        filter.allow(SomeModel.class);
        filter.denyAll();
        filter.allow(OtherModel.class);
        // Both models must be denied because the deny‑all filter short‑circuits the chain.
        assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter should stop processing even for a previously allowed type");
        assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter should stop processing for later added filters as well");
    }

    @Test
    @DisplayName("denyAll works correctly on a fresh instance created via newInstance()")
    void denyAllOnNewInstance() {
        // Obtain a brand‑new instance via the static factory method
        ChainedModelFilter fresh = ChainedModelFilter.newInstance();
        // Ensure it's a different object from the one created in @BeforeEach
        assertNotSame(filter, fresh, "newInstance() should create a distinct ChainedModelFilter");
        // Apply denyAll and verify decision
        fresh.denyAll();
        assertEquals(FilterReply.DENY, fresh.decide(new DummyModel()), "DenyAllModelFilter on a freshly created instance must deny any model");
    }
}
