package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclasses used for type‑based filtering */
    static class ModelA extends Model {
        // No additional behaviour required for the tests
    }

    static class ModelB extends Model {
        // No additional behaviour required for the tests
    }

    @Test
    public void testNewInstanceCreatesSeparateObject() {
        ChainedModelFilter filter1 = ChainedModelFilter.newInstance();
        ChainedModelFilter filter2 = ChainedModelFilter.newInstance();

        assertNotNull(filter1);
        assertNotNull(filter2);
        assertNotSame(filter1, filter2);
    }

    @Test
    public void testDecideWithoutFiltersReturnsNeutral() {
        ChainedModelFilter chain = new ChainedModelFilter();
        Model model = new ModelA();

        FilterReply reply = chain.decide(model);
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testAllowFilterAcceptsAllowedType() {
        ChainedModelFilter chain = new ChainedModelFilter()
                .allow(ModelA.class);

        Model allowed = new ModelA();
        Model notAllowed = new ModelB();

        // Allowed type should be ACCEPTed
        assertEquals(FilterReply.ACCEPT, chain.decide(allowed));

        // Not‑allowed type should fall through to NEUTRAL (no other filters)
        assertEquals(FilterReply.NEUTRAL, chain.decide(notAllowed));
    }

    @Test
    public void testDenyFilterDeniesMatchingType() {
        ChainedModelFilter chain = new ChainedModelFilter()
                .deny(ModelB.class);

        Model denied = new ModelB();
        Model other = new ModelA();

        // Matching type should be DENYed
        assertEquals(FilterReply.DENY, chain.decide(denied));

        // Non‑matching type should be NEUTRAL (no other filters)
        assertEquals(FilterReply.NEUTRAL, chain.decide(other));
    }

    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter chain = new ChainedModelFilter()
                .allowAll();

        Model anyModel = new ModelA();
        assertEquals(FilterReply.ACCEPT, chain.decide(anyModel));

        anyModel = new ModelB();
        assertEquals(FilterReply.ACCEPT, chain.decide(anyModel));
    }

    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter chain = new ChainedModelFilter()
                .denyAll();

        Model anyModel = new ModelA();
        assertEquals(FilterReply.DENY, chain.decide(anyModel));

        anyModel = new ModelB();
        assertEquals(FilterReply.DENY, chain.decide(anyModel));
    }

    @Test
    public void testFilterChainOrderPrecedence() {
        // Chain: allow ModelA -> denyAll
        ChainedModelFilter chain = new ChainedModelFilter()
                .allow(ModelA.class)
                .denyAll();

        Model modelA = new ModelA();
        Model modelB = new ModelB();

        // The first filter (allow) should short‑circuit and return ACCEPT
        assertEquals(FilterReply.ACCEPT, chain.decide(modelA));

        // ModelA not matching denyAll, but because allow already accepted,
        // the denyAll is never reached. For a different type, denyAll applies.
        assertEquals(FilterReply.DENY, chain.decide(modelB));
    }

    @Test
    public void testMultipleFiltersMixedResults() {
        // Chain: deny ModelB, allow ModelA, allowAll
        ChainedModelFilter chain = new ChainedModelFilter()
                .deny(ModelB.class)
                .allow(ModelA.class)
                .allowAll();

        Model a = new ModelA();
        Model b = new ModelB();
        Model other = new Model() {}; // anonymous model not of A or B

        // ModelB is denied by the first filter
        assertEquals(FilterReply.DENY, chain.decide(b));

        // ModelA is accepted by the second filter (first returned NEUTRAL)
        assertEquals(FilterReply.ACCEPT, chain.decide(a));

        // Any other model reaches allowAll and is accepted
        assertEquals(FilterReply.ACCEPT, chain.decide(other));
    }

    @Test
    public void testChainReturnsNeutralWhenAllFiltersNeutral() {
        // Chain with two type‑specific filters that do not match the model
        ChainedModelFilter chain = new ChainedModelFilter()
                .allow(ModelA.class)
                .deny(ModelB.class);

        Model unknown = new Model() {}; // not ModelA nor ModelB

        // Both filters will return NEUTRAL, so decide should finally be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, chain.decide(unknown));
    }

    @Test
    public void testFluentInterfaceReturnsSameInstance() {
        ChainedModelFilter chain = new ChainedModelFilter();
        ChainedModelFilter afterAllow = chain.allow(ModelA.class);
        ChainedModelFilter afterDeny = afterAllow.deny(ModelB.class);
        ChainedModelFilter afterDenyAll = afterDeny.denyAll();
        ChainedModelFilter afterAllowAll = afterDenyAll.allowAll();

        // Each method should return the same underlying instance
        assertSame(chain, afterAllow);
        assertSame(chain, afterDeny);
        assertSame(chain, afterDenyAll);
        assertSame(chain, afterAllowAll);
    }

    @Test
    public void testDecideWithNullModelReturnsNeutral() {
        ChainedModelFilter chain = new ChainedModelFilter()
                .allowAll(); // any filter would accept a non‑null model

        // According to the implementation, a null model is passed to the underlying filter.
        // The concrete filters in Logback treat null as NEUTRAL, so we expect NEUTRAL here.
        // This test documents the behaviour without relying on internal implementation details.
        FilterReply reply = chain.decide(null);
        assertEquals(FilterReply.NEUTRAL, reply);
    }
}
