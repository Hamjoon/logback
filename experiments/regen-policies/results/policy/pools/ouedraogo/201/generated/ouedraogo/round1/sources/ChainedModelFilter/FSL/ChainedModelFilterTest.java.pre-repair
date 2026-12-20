package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclass used for type‑matching tests. */
    public static class FooModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** Another concrete Model subclass used for negative‑matching tests. */
    public static class BarModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** Helper that creates a fresh filter chain for each test. */
    private ChainedModelFilter newChain() {
        return ChainedModelFilter.newInstance();
    }

    @Test
    public void decideReturnsNeutralWhenNoFiltersAreConfigured() {
        ChainedModelFilter chain = newChain();
        Model anyModel = new FooModel();

        assertEquals(FilterReply.NEUTRAL, chain.decide(anyModel));
    }

    @Test
    public void allowFilterAcceptsMatchingType() {
        ChainedModelFilter chain = newChain()
                .allow(FooModel.class);

        Model foo = new FooModel();
        Model bar = new BarModel();

        // matching type → ACCEPT
        assertEquals(FilterReply.ACCEPT, chain.decide(foo));

        // non‑matching type → NEUTRAL (no other filters)
        assertEquals(FilterReply.NEUTRAL, chain.decide(bar));
    }

    @Test
    public void denyFilterDeniesMatchingType() {
        ChainedModelFilter chain = newChain()
                .deny(BarModel.class);

        Model foo = new FooModel();
        Model bar = new BarModel();

        // matching type → DENY
        assertEquals(FilterReply.DENY, chain.decide(bar));

        // non‑matching type → NEUTRAL
        assertEquals(FilterReply.NEUTRAL, chain.decide(foo));
    }

    @Test
    public void allowAllFilterAlwaysAccepts() {
        ChainedModelFilter chain = newChain()
                .allowAll();

        Model foo = new FooModel();
        Model bar = new BarModel();

        assertEquals(FilterReply.ACCEPT, chain.decide(foo));
        assertEquals(FilterReply.ACCEPT, chain.decide(bar));
    }

    @Test
    public void denyAllFilterAlwaysDenies() {
        ChainedModelFilter chain = newChain()
                .denyAll();

        Model foo = new FooModel();
        Model bar = new BarModel();

        assertEquals(FilterReply.DENY, chain.decide(foo));
        assertEquals(FilterReply.DENY, chain.decide(bar));
    }

    @Test
    public void firstAcceptShortCircuitsSubsequentFilters() {
        ChainedModelFilter chain = newChain()
                .allow(FooModel.class)   // will ACCEPT for FooModel
                .denyAll();               // would DENY, but should never be reached

        Model foo = new FooModel();

        assertEquals(FilterReply.ACCEPT, chain.decide(foo));
    }

    @Test
    public void firstDenyShortCircuitsSubsequentFilters() {
        ChainedModelFilter chain = newChain()
                .deny(FooModel.class)    // will DENY for FooModel
                .allowAll();            // would ACCEPT, but should never be reached

        Model foo = new FooModel();

        assertEquals(FilterReply.DENY, chain.decide(foo));
    }

    @Test
    public void neutralFollowedByAcceptReturnsAccept() {
        ChainedModelFilter chain = newChain()
                .deny(BarModel.class)   // returns NEUTRAL for FooModel
                .allow(FooModel.class); // returns ACCEPT for FooModel

        Model foo = new FooModel();

        assertEquals(FilterReply.ACCEPT, chain.decide(foo));
    }

    @Test
    public void neutralFollowedByDenyReturnsDeny() {
        ChainedModelFilter chain = newChain()
                .allow(BarModel.class) // NEUTRAL for FooModel
                .deny(FooModel.class); // DENY for FooModel

        Model foo = new FooModel();

        assertEquals(FilterReply.DENY, chain.decide(foo));
    }

    @Test
    public void chainEndsWithNeutralWhenAllFiltersAreNeutral() {
        ChainedModelFilter chain = newChain()
                .allow(BarModel.class) // NEUTRAL for FooModel
                .deny(BarModel.class); // NEUTRAL for FooModel

        Model foo = new FooModel();

        assertEquals(FilterReply.NEUTRAL, chain.decide(foo));
    }

    @Test
    public void mixedAllowAllAndDenyAllRespectsOrder() {
        // allowAll first → ACCEPT, denyAll never evaluated
        ChainedModelFilter chain1 = newChain()
                .allowAll()
                .denyAll();

        // denyAll first → DENY, allowAll never evaluated
        ChainedModelFilter chain2 = newChain()
                .denyAll()
                .allowAll();

        Model any = new FooModel();

        assertEquals(FilterReply.ACCEPT, chain1.decide(any));
        assertEquals(FilterReply.DENY, chain2.decide(any));
    }

    @Test
    public void nullModelIsHandledGracefully() {
        // The contract of ModelFilter does not forbid null; we verify that the
        // implementation does not throw NPE and returns NEUTRAL (the default
        // behaviour of the internal filters).
        ChainedModelFilter chain = newChain()
                .allowAll(); // would ACCEPT if model were non‑null

        // According to the current implementation, the underlying filter will
        // receive the null and most likely return NEUTRAL; we assert that no
        // exception bubbles up and the result is NEUTRAL.
        assertEquals(FilterReply.NEUTRAL, chain.decide(null));
    }
}
