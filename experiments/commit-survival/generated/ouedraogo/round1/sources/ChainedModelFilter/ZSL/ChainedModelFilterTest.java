package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /** Simple concrete subclasses of {@link Model} used to distinguish types in tests. */
    private static class ModelA extends Model {
        // No additional behaviour required.
    }

    private static class ModelB extends Model {
        // No additional behaviour required.
    }

    @Test
    public void testNewInstanceCreatesDistinctObject() {
        ChainedModelFilter instance = ChainedModelFilter.newInstance();
        ChainedModelFilter direct = new ChainedModelFilter();
        assertNotSame("newInstance should return a new object", instance, direct);
    }

    @Test
    public void testEmptyFilterReturnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();
        Model model = new ModelA();
        assertEquals("With no inner filters the decision must be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void testAllowFilterAcceptsMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter().allow(ModelA.class);
        Model model = new ModelA();
        assertEquals("Allow filter should ACCEPT matching model",
                FilterReply.ACCEPT, filter.decide(model));
    }

    @Test
    public void testAllowFilterNeutralForNonMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter().allow(ModelA.class);
        Model model = new ModelB();
        assertEquals("Allow filter should be NEUTRAL for non‑matching model",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void testDenyFilterDeniesMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter().deny(ModelA.class);
        Model model = new ModelA();
        assertEquals("Deny filter should DENY matching model",
                FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void testDenyFilterNeutralForNonMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter().deny(ModelA.class);
        Model model = new ModelB();
        assertEquals("Deny filter should be NEUTRAL for non‑matching model",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();
        Model model = new ModelA(); // any model
        assertEquals("DenyAll filter must always DENY",
                FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();
        Model model = new ModelB(); // any model
        assertEquals("AllowAll filter must always ACCEPT",
                FilterReply.ACCEPT, filter.decide(model));
    }

    @Test
    public void testChainRespectsFirstDecisiveFilter_DenyFirst() {
        // deny is added before allow – the deny should win.
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(ModelA.class)
                .allow(ModelA.class);
        Model model = new ModelA();
        assertEquals("First decisive filter (DENY) should be returned",
                FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void testChainRespectsFirstDecisiveFilter_AllowFirst() {
        // allow is added before deny – the allow should win.
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(ModelA.class)
                .deny(ModelA.class);
        Model model = new ModelA();
        assertEquals("First decisive filter (ACCEPT) should be returned",
                FilterReply.ACCEPT, filter.decide(model));
    }

    @Test
    public void testChainContinuesAfterNeutral() {
        // First filter is neutral for ModelA, second filter accepts it.
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(ModelB.class)   // neutral for ModelA
                .allow(ModelA.class); // accepts ModelA
        Model model = new ModelA();
        assertEquals("Should return ACCEPT after neutral filter",
                FilterReply.ACCEPT, filter.decide(model));
    }

    @Test
    public void testChainAllNeutralResultsInNeutral() {
        // Both filters are neutral for ModelA.
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(ModelB.class)
                .allow(ModelB.class);
        Model model = new ModelA();
        assertEquals("When all inner filters are NEUTRAL the result must be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void testAllowAllOverridesLaterDeny() {
        // AllowAll should short‑circuit before the later deny.
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll()
                .deny(ModelA.class);
        Model model = new ModelA();
        assertEquals("AllowAll should cause immediate ACCEPT", FilterReply.ACCEPT, filter.decide(model));
    }

    @Test
    public void testDenyAllOverridesLaterAllow() {
        // DenyAll should short‑circuit before the later allow.
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll()
                .allow(ModelA.class);
        Model model = new ModelA();
        assertEquals("DenyAll should cause immediate DENY", FilterReply.DENY, filter.decide(model));
    }
}
