package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclass used for testing. */
    public static class FooModel extends Model {
        public FooModel() { }
    }

    /** Another concrete Model subclass used for type‑mismatch tests. */
    public static class BarModel extends Model {
        public BarModel() { }
    }

    @Test
    public void decideReturnsNeutralWhenNoFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        Model model = new FooModel();

        assertEquals(FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void allowFilterAcceptsMatchingType() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(FooModel.class); // Allow only FooModel

        Model foo = new FooModel();
        Model bar = new BarModel();

        // Matching type → ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(foo));

        // Non‑matching type → NEUTRAL (no other filters)
        assertEquals(FilterReply.NEUTRAL, filter.decide(bar));
    }

    @Test
    public void denyFilterDeniesMatchingType() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(FooModel.class); // Deny only FooModel

        Model foo = new FooModel();
        Model bar = new BarModel();

        // Matching type → DENY
        assertEquals(FilterReply.DENY, filter.decide(foo));

        // Non‑matching type → NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.decide(bar));
    }

    @Test
    public void allowAllOverridesLaterFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allowAll()                // always ACCEPT
                .deny(FooModel.class);     // would DENY FooModel if evaluated

        Model foo = new FooModel();

        // The first filter (allowAll) should short‑circuit and return ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(foo));
    }

    @Test
    public void denyAllOverridesLaterFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .denyAll()                 // always DENY
                .allow(FooModel.class);    // would ACCEPT FooModel if evaluated

        Model foo = new FooModel();

        // The first filter (denyAll) should short‑circuit and return DENY
        assertEquals(FilterReply.DENY, filter.decide(foo));
    }

    @Test
    public void neutralThenAcceptStopsEvaluation() {
        // First filter is a deny for BarModel (returns NEUTRAL for FooModel)
        // Second filter is allow for FooModel (returns ACCEPT)
        // Third filter would deny all, but must not be reached.
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(BarModel.class)      // DENY only BarModel
                .allow(FooModel.class)     // ACCEPT only FooModel
                .denyAll();                // would DENY everything

        Model foo = new FooModel();

        // Expect ACCEPT from the second filter; third filter never consulted.
        assertEquals(FilterReply.ACCEPT, filter.decide(foo));
    }

    @Test
    public void neutralThenDenyStopsEvaluation() {
        // First filter is allow for BarModel (NEUTRAL for FooModel)
        // Second filter is deny for FooModel (DENY)
        // Third filter would allow all, but must not be reached.
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(BarModel.class)     // ACCEPT only BarModel
                .deny(FooModel.class)      // DENY only FooModel
                .allowAll();               // would ACCEPT everything

        Model foo = new FooModel();

        // Expect DENY from the second filter; third filter never consulted.
        assertEquals(FilterReply.DENY, filter.decide(foo));
    }

    @Test
    public void chainingMethodsReturnSameInstance() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();

        ChainedModelFilter afterAllow = filter.allow(FooModel.class);
        assertSame(filter, afterAllow);

        ChainedModelFilter afterDeny = filter.deny(BarModel.class);
        assertSame(filter, afterDeny);

        ChainedModelFilter afterAllowAll = filter.allowAll();
        assertSame(filter, afterAllowAll);

        ChainedModelFilter afterDenyAll = filter.denyAll();
        assertSame(filter, afterDenyAll);
    }

    @Test
    public void mixedFiltersProduceExpectedOrderBehaviour() {
        // Build a chain: deny FooModel, allow BarModel, allowAll
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(FooModel.class)      // DENY FooModel
                .allow(BarModel.class)     // ACCEPT BarModel
                .allowAll();               // ACCEPT everything else

        Model foo = new FooModel();
        Model bar = new BarModel();
        Model other = new Model() { }; // anonymous Model not matching any specific class

        // FooModel is denied by first filter
        assertEquals(FilterReply.DENY, filter.decide(foo));

        // BarModel is neutral on first, accepted on second
        assertEquals(FilterReply.ACCEPT, filter.decide(bar));

        // Other model is neutral on first two, accepted by allowAll
        assertEquals(FilterReply.ACCEPT, filter.decide(other));
    }
}
