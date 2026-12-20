package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ChainedModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Factory method {@code newInstance()}</li>
 *   <li>Fluent builder methods {@code allow}, {@code deny},
 *       {@code allowAll} and {@code denyAll}</li>
 *   <li>Decision logic in {@code decide(Model)}</li>
 *   <li>Edge‑cases concerning filter order and empty filter chain</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are created
 * through their public constructors or factory methods as required by the
 * task description.
 */
public class ChainedModelFilterTest {

    /** Simple concrete subclass of {@link Model} used for type‑specific tests. */
    private static class TestModel extends Model {
        // No extra behaviour required – the class exists solely to have a
        // distinct runtime type that can be referenced in allow/deny calls.
    }

    /** Helper to create a fresh {@link TestModel} instance. */
    private Model newTestModel() {
        return new TestModel();
    }

    /* --------------------------------------------------------------------- */
    /* 1. Factory method                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewInstance_returnsNonNullAndIsFresh() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull("newInstance() must not return null", filter);
        // A newly created filter without any added ModelFilter must return NEUTRAL.
        assertEquals(FilterReply.NEUTRAL, filter.decide(newTestModel()));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Fluent builder methods                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAllow_returnsSameInstance_andAddsAllowFilter() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allow(TestModel.class);
        assertSame("allow() must return the same instance for chaining", filter, returned);
        // With an allow filter for TestModel, the decision must be ACCEPT.
        assertEquals(FilterReply.ACCEPT, filter.decide(newTestModel()));
    }

    @Test
    public void testDeny_returnsSameInstance_andAddsDenyFilter() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.deny(TestModel.class);
        assertSame("deny() must return the same instance for chaining", filter, returned);
        // With a deny filter for TestModel, the decision must be DENY.
        assertEquals(FilterReply.DENY, filter.decide(newTestModel()));
    }

    @Test
    public void testAllowAll_returnsSameInstance_andAddsAllowAllFilter() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allowAll();
        assertSame("allowAll() must return the same instance for chaining", filter, returned);
        // AllowAll should ACCEPT any model, regardless of its type.
        assertEquals(FilterReply.ACCEPT, filter.decide(newTestModel()));
        assertEquals(FilterReply.ACCEPT, filter.decide(new Model()));
    }

    @Test
    public void testDenyAll_returnsSameInstance_andAddsDenyAllFilter() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.denyAll();
        assertSame("denyAll() must return the same instance for chaining", filter, returned);
        // DenyAll should DENY any model, regardless of its type.
        assertEquals(FilterReply.DENY, filter.decide(newTestModel()));
        assertEquals(FilterReply.DENY, filter.decide(new Model()));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Decision logic – basic scenarios                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDecide_withoutAnyFilters_returnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();
        assertEquals("Empty filter chain must yield NEUTRAL", FilterReply.NEUTRAL, filter.decide(newTestModel()));
    }

    @Test
    public void testDecide_withAllowThenDenyAll_respectsFirstAccept() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(TestModel.class)   // should ACCEPT
                .denyAll();               // would DENY, but never reached
        assertEquals(FilterReply.ACCEPT, filter.decide(newTestModel()));
    }

    @Test
    public void testDecide_withDenyAllThenAllow_respectsFirstDeny() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll()               // should DENY immediately
                .allow(TestModel.class); // never evaluated
        assertEquals(FilterReply.DENY, filter.decide(newTestModel()));
    }

    @Test
    public void testDecide_multipleFilters_neutralContinues() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(TestModel.class)   // ACCEPT for TestModel
                .deny(TestModel.class);   // DENY for TestModel but never reached
        // First filter ACCEPTs, so result is ACCEPT
        assertEquals(FilterReply.ACCEPT, filter.decide(newTestModel()));
    }

    @Test
    public void testDecide_neutralWhenNoFilterMatches() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(TestModel.class); // only matches TestModel
        // Pass a plain Model instance that does NOT match the allowed type
        assertEquals(FilterReply.NEUTRAL, filter.decide(new Model()));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Edge cases – unusual but legal usage                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAllow_andDenySameType_firstWins() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(TestModel.class)   // first filter DENY
                .allow(TestModel.class); // second filter ACCEPT (never reached)
        assertEquals(FilterReply.DENY, filter.decide(newTestModel()));
    }

    @Test
    public void testAllowAll_thenDenySpecificType_specificDenyIgnored() {
        // AllowAll returns ACCEPT immediately, so later deny does not affect result.
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll()
                .deny(TestModel.class);
        assertEquals(FilterReply.ACCEPT, filter.decide(newTestModel()));
    }

    @Test
    public void testDenyAll_thenAllowSpecificType_specificAllowIgnored() {
        // DenyAll returns DENY immediately, so later allow does not affect result.
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll()
                .allow(TestModel.class);
        assertEquals(FilterReply.DENY, filter.decide(newTestModel()));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Defensive / null handling (behaviour defined by underlying   */
    /*    filter implementations). The public API does not document NPE   */
    /*    for null arguments, but we verify that a NullPointerException   */
    /*    is thrown when a null class is supplied – this is the most       */
    /*    reasonable contract given the internal filter constructors.      */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAllow_nullClass_throwsNullPointerException() {
        new ChainedModelFilter().allow(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDeny_nullClass_throwsNullPointerException() {
        new ChainedModelFilter().deny(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDecide_nullModel_throwsNullPointerException() {
        new ChainedModelFilter().decide(null);
    }
}
