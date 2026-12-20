package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete Model subclasses to differentiate allowed/denied types */
    /* --------------------------------------------------------------------- */
    public static class DummyModel extends Model {
        // No additional behaviour needed for the tests
    }

    public static class AnotherModel extends Model {
        // No additional behaviour needed for the tests
    }

    /* --------------------------------------------------------------------- */
    /* 1. Empty chain – should return NEUTRAL for any model */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDecideWithEmptyChainReturnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();
        Model anyModel = new DummyModel();

        FilterReply reply = filter.decide(anyModel);
        assertEquals("Empty chain must yield NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /* --------------------------------------------------------------------- */
    /* 2. allowAll – should always ACCEPT regardless of model type */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        assertEquals(FilterReply.ACCEPT, filter.decide(dummy));
        assertEquals(FilterReply.ACCEPT, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 3. denyAll – should always DENY regardless of model type */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        assertEquals(FilterReply.DENY, filter.decide(dummy));
        assertEquals(FilterReply.DENY, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 4. allow(Class) – ACCEPT for matching type, NEUTRAL otherwise */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAllowSpecificType() {
        ChainedModelFilter filter = new ChainedModelFilter().allow(DummyModel.class);

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        assertEquals("Allowed type must be ACCEPTed", FilterReply.ACCEPT, filter.decide(dummy));
        assertEquals("Non‑allowed type must stay NEUTRAL", FilterReply.NEUTRAL, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 5. deny(Class) – DENY for matching type, NEUTRAL otherwise */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDenySpecificType() {
        ChainedModelFilter filter = new ChainedModelFilter().deny(DummyModel.class);

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        assertEquals("Denied type must be DENYed", FilterReply.DENY, filter.decide(dummy));
        assertEquals("Non‑denied type must stay NEUTRAL", FilterReply.NEUTRAL, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Order of filters – first decisive filter wins */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFilterOrderFirstWins() {
        // Chain: allow DummyModel, then deny DummyModel, then denyAll
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class)   // should ACCEPT DummyModel
                .deny(DummyModel.class)    // should never be reached for DummyModel
                .denyAll();                // should never be reached for DummyModel

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        // DummyModel matches first filter → ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(dummy));

        // AnotherModel does not match first two filters → reaches denyAll → DENY
        assertEquals(FilterReply.DENY, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 7. Mixed allow/deny – later filter only consulted when earlier is NEUTRAL */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMixedAllowDenyChain() {
        // Chain: deny DummyModel, then allow AnotherModel
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class)
                .allow(AnotherModel.class);

        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        // DummyModel denied by first filter → DENY, second filter ignored
        assertEquals(FilterReply.DENY, filter.decide(dummy));

        // AnotherModel not denied by first (NEUTRAL) → allowed by second → ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 8. Chain ending with neutral – should return NEUTRAL */
    /* --------------------------------------------------------------------- */
    @Test
    public void testChainEndsWithNeutral() {
        // Chain: allow DummyModel, then allow AnotherModel (both specific)
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class)
                .allow(AnotherModel.class);

        // Model of a third type (plain Model) matches none → NEUTRAL
        Model generic = new Model();

        assertEquals(FilterReply.NEUTRAL, filter.decide(generic));
    }

    /* --------------------------------------------------------------------- */
    /* 9. Re‑using the same ChainedModelFilter instance – filters accumulate */
    /* --------------------------------------------------------------------- */
    @Test
    public void testReusingFilterInstanceAccumulatesFilters() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // First add an allow for DummyModel
        filter.allow(DummyModel.class);
        Model dummy = new DummyModel();
        Model another = new AnotherModel();

        assertEquals(FilterReply.ACCEPT, filter.decide(dummy));
        assertEquals(FilterReply.NEUTRAL, filter.decide(another));

        // Now add a denyAll – it should now dominate for any model
        filter.denyAll();

        assertEquals(FilterReply.DENY, filter.decide(dummy));
        assertEquals(FilterReply.DENY, filter.decide(another));
    }

    /* --------------------------------------------------------------------- */
    /* 10. Factory method newInstance() creates a fresh filter */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFactoryMethodCreatesIndependentInstance() {
        ChainedModelFilter filter1 = ChainedModelFilter.newInstance().allowAll();
        ChainedModelFilter filter2 = ChainedModelFilter.newInstance().denyAll();

        Model any = new DummyModel();

        assertEquals("First instance should ACCEPT", FilterReply.ACCEPT, filter1.decide(any));
        assertEquals("Second instance should DENY", FilterReply.DENY, filter2.decide(any));
    }
}
