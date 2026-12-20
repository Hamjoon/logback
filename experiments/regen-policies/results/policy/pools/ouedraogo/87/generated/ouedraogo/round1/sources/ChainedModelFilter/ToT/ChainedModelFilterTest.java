package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclass used for type‑specific tests. */
    public static class TestModelA extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** Another concrete Model subclass to verify neutral behaviour. */
    public static class TestModelB extends Model {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testNewInstanceCreatesIndependentInstance() {
        ChainedModelFilter f1 = ChainedModelFilter.newInstance();
        ChainedModelFilter f2 = ChainedModelFilter.newInstance();

        // The two instances should be distinct objects.
        assertNotSame(f1, f2);
    }

    @Test
    public void testAllowAddsAllowFilterAndAcceptsAllowedModel() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(TestModelA.class);

        Model modelA = new TestModelA();
        Model modelB = new TestModelB();

        // Model of the allowed type should be ACCEPTed.
        assertEquals(FilterReply.ACCEPT, filter.decide(modelA));

        // Model of a different type should be NEUTRAL (no other filters present).
        assertEquals(FilterReply.NEUTRAL, filter.decide(modelB));
    }

    @Test
    public void testDenyAddsDenyFilterAndDeniesAllowedModel() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(TestModelA.class);

        Model modelA = new TestModelA();
        Model modelB = new TestModelB();

        // Model of the denied type should be DENYed.
        assertEquals(FilterReply.DENY, filter.decide(modelA));

        // Different type should be NEUTRAL because the deny filter does not apply.
        assertEquals(FilterReply.NEUTRAL, filter.decide(modelB));
    }

    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .denyAll();

        Model anyModel = new TestModelA();
        assertEquals(FilterReply.DENY, filter.decide(anyModel));

        anyModel = new TestModelB();
        assertEquals(FilterReply.DENY, filter.decide(anyModel));
    }

    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allowAll();

        Model anyModel = new TestModelA();
        assertEquals(FilterReply.ACCEPT, filter.decide(anyModel));

        anyModel = new TestModelB();
        assertEquals(FilterReply.ACCEPT, filter.decide(anyModel));
    }

    @Test
    public void testDecideNeutralWhenNoFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance(); // no filters added
        Model anyModel = new TestModelA();
        assertEquals(FilterReply.NEUTRAL, filter.decide(anyModel));
    }

    @Test
    public void testDecideStopsAtFirstNonNeutral() {
        // Chain: allow(TestModelA) then deny(TestModelA)
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(TestModelA.class)
                .deny(TestModelA.class);

        Model modelA = new TestModelA();

        // The first filter (allow) returns ACCEPT, so the chain must stop there.
        assertEquals(FilterReply.ACCEPT, filter.decide(modelA));
    }

    @Test
    public void testDecideRespectsOrderWhenFirstIsDeny() {
        // Chain: deny(TestModelA) then allow(TestModelA)
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(TestModelA.class)
                .allow(TestModelA.class);

        Model modelA = new TestModelA();

        // The first filter (deny) returns DENY, chain stops, later allow never evaluated.
        assertEquals(FilterReply.DENY, filter.decide(modelA));
    }

    @Test
    public void testDecideNeutralWhenAllFiltersReturnNeutral() {
        // Only an allow filter for TestModelA, but we pass TestModelB.
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(TestModelA.class)
                .deny(TestModelB.class); // this also returns NEUTRAL for TestModelA

        Model model = new TestModelB(); // not matched by either filter
        assertEquals(FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void testMixedFiltersWithNeutralIntermediate() {
        // Chain: deny(TestModelA) -> allowAll() -> allow(TestModelB)
        // For TestModelA we expect DENY (first filter). For TestModelB we expect ACCEPT (allowAll is after deny but deny returns NEUTRAL for TestModelB).
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(TestModelA.class)
                .allowAll()
                .allow(TestModelB.class);

        Model modelA = new TestModelA();
        Model modelB = new TestModelB();

        // ModelA is denied by the first filter.
        assertEquals(FilterReply.DENY, filter.decide(modelA));

        // ModelB is not affected by the first filter (NEUTRAL), then allowAll returns ACCEPT.
        assertEquals(FilterReply.ACCEPT, filter.decide(modelB));
    }
}
