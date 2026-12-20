package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify type‑based filtering.
     */
    private static class TestModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * Verify that the static factory creates a non‑null instance of the expected type.
     */
    @Test
    public void testNewInstanceCreatesObject() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull("newInstance() must not return null", filter);
        assertTrue("newInstance() must return a ChainedModelFilter", filter instanceof ChainedModelFilter);
    }

    /**
     * When no filters are configured the decision must be {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideWithoutFiltersReturnsNeutral() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        Model model = new Model();
        assertEquals("Without any filters the reply should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    /**
     * An {@code allow} filter should ACCEPT a model whose class matches the allowed type
     * and otherwise fall through to NEUTRAL.
     */
    @Test
    public void testAllowFilterAcceptsMatchingType() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(TestModel.class);

        // Matching type → ACCEPT
        Model allowed = new TestModel();
        assertEquals("Allow filter should ACCEPT matching type",
                FilterReply.ACCEPT, filter.decide(allowed));

        // Non‑matching type → NEUTRAL (no other filter present)
        Model other = new Model();
        assertEquals("Allow filter should be NEUTRAL for non‑matching type",
                FilterReply.NEUTRAL, filter.decide(other));
    }

    /**
     * An {@code deny} filter should DENY a model whose class matches the denied type
     * and otherwise fall through to NEUTRAL.
     */
    @Test
    public void testDenyFilterDeniesMatchingType() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .deny(TestModel.class);

        // Matching type → DENY
        Model denied = new TestModel();
        assertEquals("Deny filter should DENY matching type",
                FilterReply.DENY, filter.decide(denied));

        // Non‑matching type → NEUTRAL
        Model other = new Model();
        assertEquals("Deny filter should be NEUTRAL for non‑matching type",
                FilterReply.NEUTRAL, filter.decide(other));
    }

    /**
     * {@code allowAll} must ACCEPT any model, regardless of its type.
     */
    @Test
    public void testAllowAllAcceptsEverything() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allowAll();

        assertEquals("allowAll should ACCEPT a generic Model",
                FilterReply.ACCEPT, filter.decide(new Model()));
        assertEquals("allowAll should ACCEPT a TestModel",
                FilterReply.ACCEPT, filter.decide(new TestModel()));
    }

    /**
     * {@code denyAll} must DENY any model, regardless of its type.
     */
    @Test
    public void testDenyAllDeniesEverything() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .denyAll();

        assertEquals("denyAll should DENY a generic Model",
                FilterReply.DENY, filter.decide(new Model()));
        assertEquals("denyAll should DENY a TestModel",
                FilterReply.DENY, filter.decide(new TestModel()));
    }

    /**
     * The first filter that returns ACCEPT or DENY must short‑circuit the chain.
     */
    @Test
    public void testFilterOrderFirstMatchWins() {
        // First filter DENY, second filter ACCEPT → overall DENY
        ChainedModelFilter denyFirst = ChainedModelFilter.newInstance()
                .deny(TestModel.class)
                .allowAll(); // would accept any model if reached
        assertEquals("First matching filter (DENY) must win",
                FilterReply.DENY, denyFirst.decide(new TestModel()));

        // First filter ACCEPT, second filter DENY → overall ACCEPT
        ChainedModelFilter acceptFirst = ChainedModelFilter.newInstance()
                .allow(TestModel.class)
                .denyAll(); // would deny any model if reached
        assertEquals("First matching filter (ACCEPT) must win",
                FilterReply.ACCEPT, acceptFirst.decide(new TestModel()));
    }

    /**
     * Passing {@code null} as the model to {@link #decide(Model)} should result in a
     * {@link NullPointerException}. The implementation iterates over the configured
     * filters and forwards the model; a null model will inevitably cause an NPE in the
     * underlying filter implementation, which is the expected contract.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allowAll(); // any filter is fine – we just need to trigger the call
        filter.decide(null);
    }

    /**
     * Supplying {@code null} as the allowed/denied type to {@code allow} or {@code deny}
     * must result in a {@link NullPointerException}. The method adds a new filter that
     * stores the class reference; a null reference is illegal.
     */
    @Test(expected = NullPointerException.class)
    public void testAllowWithNullClassThrowsNPE() {
        ChainedModelFilter.newInstance().allow(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDenyWithNullClassThrowsNPE() {
        ChainedModelFilter.newInstance().deny(null);
    }

    /**
     * Verify that the internal list of filters grows as expected when the same method
     * is called repeatedly. This is an indirect test – we check the observable behaviour
     * after adding several identical filters.
     */
    @Test
    public void testMultipleAllowCallsStackFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allow(TestModel.class)
                .allow(TestModel.class); // second identical filter

        // The first filter already returns ACCEPT, the second is never reached.
        // The test simply ensures no exception and the expected reply.
        assertEquals("Multiple allow filters should still result in ACCEPT for matching type",
                FilterReply.ACCEPT, filter.decide(new TestModel()));
    }

    /**
     * Verify that chaining a {@code denyAll} after an {@code allowAll} still results in
     * DENY because the denyAll filter is evaluated later and the earlier allowAll
     * already returned ACCEPT. This confirms short‑circuit behaviour.
     */
    @Test
    public void testAllowAllFollowedByDenyAllStillAccepts() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .allowAll()
                .denyAll();

        // allowAll returns ACCEPT immediately; denyAll is never consulted.
        assertEquals("First ACCEPT should short‑circuit subsequent DENY",
                FilterReply.ACCEPT, filter.decide(new Model()));
    }

    /**
     * Verify that chaining a {@code denyAll} before an {@code allowAll} results in DENY.
     */
    @Test
    public void testDenyAllFollowedByAllowAllDenies() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance()
                .denyAll()
                .allowAll();

        // denyAll returns DENY immediately; allowAll is never consulted.
        assertEquals("First DENY should short‑circuit subsequent ACCEPT",
                FilterReply.DENY, filter.decide(new Model()));
    }
}
