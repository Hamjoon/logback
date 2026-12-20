package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclasses used only for type‑matching tests. */
    static class FooModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    static class BarModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** Helper to create a fresh ChainedModelFilter. */
    private ChainedModelFilter fresh() {
        return ChainedModelFilter.newInstance();
    }

    /** 1️⃣  verify that a newly created filter with no rules returns NEUTRAL for any model. */
    @Test
    public void decide_NoFilters_ReturnsNeutral() {
        ChainedModelFilter filter = fresh();
        Model any = new Model();
        assertEquals(FilterReply.NEUTRAL, filter.decide(any));
    }

    /** 2️⃣  allow() must add an AllowModelFilter that accepts the given type and returns NEUTRAL for others. */
    @Test
    public void decide_AllowSpecificType() {
        ChainedModelFilter filter = fresh().allow(FooModel.class);

        Model foo = new FooModel();
        Model bar = new BarModel();

        // FooModel should be accepted
        assertEquals(FilterReply.ACCEPT, filter.decide(foo));

        // BarModel is not allowed → neutral (no other filters)
        assertEquals(FilterReply.NEUTRAL, filter.decide(bar));
    }

    /** 3️⃣  deny() must add a DenyModelFilter that rejects the given type and returns NEUTRAL for others. */
    @Test
    public void decide_DenySpecificType() {
        ChainedModelFilter filter = fresh().deny(BarModel.class);

        Model foo = new FooModel();
        Model bar = new BarModel();

        // BarModel should be denied
        assertEquals(FilterReply.DENY, filter.decide(bar));

        // FooModel is not denied → neutral
        assertEquals(FilterReply.NEUTRAL, filter.decide(foo));
    }

    /** 4️⃣  allowAll() must short‑circuit the chain and always return ACCEPT. */
    @Test
    public void decide_AllowAllAlwaysAccepts() {
        ChainedModelFilter filter = fresh().allowAll();

        Model foo = new FooModel();
        Model bar = new BarModel();
        Model generic = new Model();

        assertEquals(FilterReply.ACCEPT, filter.decide(foo));
        assertEquals(FilterReply.ACCEPT, filter.decide(bar));
        assertEquals(FilterReply.ACCEPT, filter.decide(generic));
    }

    /** 5️⃣  denyAll() must short‑circuit the chain and always return DENY. */
    @Test
    public void decide_DenyAllAlwaysDenies() {
        ChainedModelFilter filter = fresh().denyAll();

        Model foo = new FooModel();
        Model bar = new BarModel();
        Model generic = new Model();

        assertEquals(FilterReply.DENY, filter.decide(foo));
        assertEquals(FilterReply.DENY, filter.decide(bar));
        assertEquals(FilterReply.DENY, filter.decide(generic));
    }

    /** 6️⃣  Chain order matters – the first decisive filter wins and later filters are ignored. */
    @Test
    public void decide_ChainStopsAtFirstDecision() {
        // allowAll first → ACCEPT, denyAll later must never be consulted
        ChainedModelFilter filter = fresh()
                .allowAll()
                .denyAll(); // should be ignored

        Model any = new Model();
        assertEquals(FilterReply.ACCEPT, filter.decide(any));

        // reverse order: denyAll first → DENY, allowAll later ignored
        ChainedModelFilter filter2 = fresh()
                .denyAll()
                .allowAll();

        assertEquals(FilterReply.DENY, filter2.decide(any));
    }

    /** 7️⃣  Multiple filters that are all neutral should result in a final NEUTRAL reply. */
    @Test
    public void decide_MultipleNeutralFilters_ReturnsNeutral() {
        ChainedModelFilter filter = fresh()
                .allow(FooModel.class)   // neutral for BarModel
                .deny(BarModel.class);   // neutral for FooModel

        // Model that matches none of the specific rules
        Model generic = new Model();
        assertEquals(FilterReply.NEUTRAL, filter.decide(generic));

        // FooModel is accepted, not neutral → ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(new FooModel()));

        // BarModel is denied, not neutral → DENY
        assertEquals(FilterReply.DENY, filter.decide(new BarModel()));
    }

    /** 8️⃣  The fluent methods (allow, deny, allowAll, denyAll) must return the same instance for chaining. */
    @Test
    public void fluentMethods_ReturnSameInstance() {
        ChainedModelFilter filter = fresh();
        ChainedModelFilter afterAllow = filter.allow(FooModel.class);
        ChainedModelFilter afterDeny = afterAllow.deny(BarModel.class);
        ChainedModelFilter afterAllowAll = afterDeny.allowAll();
        ChainedModelFilter afterDenyAll = afterAllowAll.denyAll();

        assertSame(filter, afterAllow);
        assertSame(filter, afterDeny);
        assertSame(filter, afterAllowAll);
        assertSame(filter, afterDenyAll);
    }

    /** 9️⃣  newInstance() must produce a distinct object each call. */
    @Test
    public void newInstance_ProducesDistinctObjects() {
        ChainedModelFilter a = ChainedModelFilter.newInstance();
        ChainedModelFilter b = ChainedModelFilter.newInstance();
        assertNotSame(a, b);
    }

    /** 🔟  Passing a null model should result in a NullPointerException (the implementation dereferences the argument). */
    @Test(expected = NullPointerException.class)
    public void decide_NullModel_ThrowsNPE() {
        ChainedModelFilter filter = fresh().allowAll();
        filter.decide(null); // expected NPE
    }
}
