package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ChainedModelFilterTest {

    /** Simple concrete subclasses of {@link Model} used for type‑based filtering tests. */
    public static class MyModel extends Model { }
    public static class AnotherModel extends Model { }

    /** Helper to create a fresh, empty filter chain. */
    private ChainedModelFilter fresh() {
        return new ChainedModelFilter();
    }

    @Test
    public void newInstanceCreatesIndependentObject() {
        ChainedModelFilter f1 = ChainedModelFilter.newInstance();
        ChainedModelFilter f2 = ChainedModelFilter.newInstance();

        assertNotNull(f1);
        assertNotNull(f2);
        assertNotSame("newInstance should return a new object each call", f1, f2);
    }

    @Test
    public void allowAddsAllowFilterAndAcceptsAllowedModel() {
        ChainedModelFilter filter = fresh().allow(MyModel.class);

        FilterReply reply = filter.decide(new MyModel());
        assertEquals("Allowed model type should be ACCEPTed", FilterReply.ACCEPT, reply);

        // a different type should be NEUTRAL because only one filter is present
        FilterReply other = filter.decide(new AnotherModel());
        assertEquals("Non‑allowed model type should be NEUTRAL", FilterReply.NEUTRAL, other);
    }

    @Test
    public void denyAddsDenyFilterAndDeniesDeniedModel() {
        ChainedModelFilter filter = fresh().deny(MyModel.class);

        FilterReply reply = filter.decide(new MyModel());
        assertEquals("Denied model type should be DENYed", FilterReply.DENY, reply);

        // a different type should be NEUTRAL because only one filter is present
        FilterReply other = filter.decide(new AnotherModel());
        assertEquals("Non‑denied model type should be NEUTRAL", FilterReply.NEUTRAL, other);
    }

    @Test
    public void allowAllAcceptsEveryModel() {
        ChainedModelFilter filter = fresh().allowAll();

        assertEquals(FilterReply.ACCEPT, filter.decide(new Model()));
        assertEquals(FilterReply.ACCEPT, filter.decide(new MyModel()));
        assertEquals(FilterReply.ACCEPT, filter.decide(new AnotherModel()));
    }

    @Test
    public void denyAllDeniesEveryModel() {
        ChainedModelFilter filter = fresh().denyAll();

        assertEquals(FilterReply.DENY, filter.decide(new Model()));
        assertEquals(FilterReply.DENY, filter.decide(new MyModel()));
        assertEquals(FilterReply.DENY, filter.decide(new AnotherModel()));
    }

    @Test
    public void chainStopsAtFirstAccept() {
        // order: allow MyModel → denyAll
        ChainedModelFilter filter = fresh()
                .allow(MyModel.class)
                .denyAll();

        // MyModel matches the first filter, so ACCEPT should be returned immediately
        assertEquals(FilterReply.ACCEPT, filter.decide(new MyModel()));

        // AnotherModel does not match the first filter, so it falls through to denyAll → DENY
        assertEquals(FilterReply.DENY, filter.decide(new AnotherModel()));
    }

    @Test
    public void chainStopsAtFirstDeny() {
        // order: denyAll → allowAll
        ChainedModelFilter filter = fresh()
                .denyAll()
                .allowAll();

        // First filter denies everything, later filters are never consulted
        assertEquals(FilterReply.DENY, filter.decide(new Model()));
        assertEquals(FilterReply.DENY, filter.decide(new MyModel()));
    }

    @Test
    public void noFiltersYieldNeutral() {
        ChainedModelFilter filter = fresh();
        assertEquals("With no filters the reply must be NEUTRAL", FilterReply.NEUTRAL, filter.decide(new Model()));
    }

    @Test(expected = NullPointerException.class)
    public void allowNullClassThrowsNPE() {
        fresh().allow(null);
    }

    @Test(expected = NullPointerException.class)
    public void denyNullClassThrowsNPE() {
        fresh().deny(null);
    }

    @Test
    public void fluentInterfaceReturnsSameInstance() {
        ChainedModelFilter filter = fresh();
        ChainedModelFilter returned = filter.allow(MyModel.class)
                                            .deny(AnotherModel.class)
                                            .allowAll()
                                            .denyAll();

        assertSame("Each configuration method must return the same instance for chaining", filter, returned);
    }

    @Test
    public void mixedAllowAndDenyWithNeutralFallback() {
        // allow MyModel, deny AnotherModel, then neutral for any other type
        ChainedModelFilter filter = fresh()
                .allow(MyModel.class)
                .deny(AnotherModel.class);

        // MyModel → ACCEPT
        assertThat(filter.decide(new MyModel()), is(FilterReply.ACCEPT));

        // AnotherModel → DENY
        assertThat(filter.decide(new AnotherModel()), is(FilterReply.DENY));

        // Plain Model (neither allowed nor denied) → NEUTRAL
        assertThat(filter.decide(new Model()), is(FilterReply.NEUTRAL));
    }
}
