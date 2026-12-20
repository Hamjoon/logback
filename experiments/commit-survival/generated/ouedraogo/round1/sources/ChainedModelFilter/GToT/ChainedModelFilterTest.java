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
 *   <li>Builder‑style methods {@code allow(..)}, {@code deny(..)},
 *       {@code allowAll()}, {@code denyAll()}</li>
 *   <li>Decision logic in {@code decide(Model)}</li>
 *   <li>Edge cases such as empty filter chain, ordering of filters and
 *       handling of {@code null} arguments.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created through the
 * public constructors / factories supplied by the library.
 */
public class ChainedModelFilterTest {

    /** Simple concrete subclass of {@link Model} used for type‑specific tests. */
    private static class DummyModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    /** --------------------------------------------------------------------- *
     *  1.  Factory method & constructor
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstanceCreatesNonNullObject() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull("newInstance() must not return null", filter);
        assertTrue("Returned object must be a ChainedModelFilter",
                filter instanceof ChainedModelFilter);
    }

    @Test
    public void testPublicConstructorCreatesObject() {
        ChainedModelFilter filter = new ChainedModelFilter();
        assertNotNull("Constructor must produce a usable instance", filter);
    }

    /** --------------------------------------------------------------------- *
     *  2.  allow(..) – should add an AllowModelFilter that ACCEPTs the given type
     *  --------------------------------------------------------------------- */
    @Test
    public void testAllowAddsAllowFilterAndAcceptsAllowedType() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class);

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);

        assertEquals("Allowed type should be ACCEPTed", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testAllowDoesNotAcceptOtherTypes() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class);

        Model other = new Model(); // plain Model, not DummyModel
        FilterReply reply = filter.decide(other);

        // With only an AllowModelFilter in the chain the result must be NEUTRAL
        // because the filter does not recognise the type.
        assertEquals("Non‑allowed type must result in NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /** --------------------------------------------------------------------- *
     *  3.  deny(..) – should add a DenyModelFilter that DENYs the given type
     *  --------------------------------------------------------------------- */
    @Test
    public void testDenyAddsDenyFilterAndDeniesDeniedType() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class);

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);

        assertEquals("Denied type should be DENYed", FilterReply.DENY, reply);
    }

    @Test
    public void testDenyDoesNotAffectOtherTypes() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class);

        Model other = new Model(); // not a DummyModel
        FilterReply reply = filter.decide(other);

        // The DenyModelFilter will return NEUTRAL for non‑matching types,
        // therefore the whole chain yields NEUTRAL.
        assertEquals("Non‑denied type must result in NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /** --------------------------------------------------------------------- *
     *  4.  allowAll() – should add an AllowAllModelFilter that always ACCEPTs
     *  --------------------------------------------------------------------- */
    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll();

        // Test with a plain Model and with the DummyModel – both must be ACCEPTed.
        Model plain = new Model();
        Model dummy = new DummyModel();

        assertEquals("allowAll must ACCEPT plain Model", FilterReply.ACCEPT,
                filter.decide(plain));
        assertEquals("allowAll must ACCEPT DummyModel", FilterReply.ACCEPT,
                filter.decide(dummy));
    }

    /** --------------------------------------------------------------------- *
     *  5.  denyAll() – should add a DenyAllModelFilter that always DENYs
     *  --------------------------------------------------------------------- */
    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll();

        Model plain = new Model();
        Model dummy = new DummyModel();

        assertEquals("denyAll must DENY plain Model", FilterReply.DENY,
                filter.decide(plain));
        assertEquals("denyAll must DENY DummyModel", FilterReply.DENY,
                filter.decide(dummy));
    }

    /** --------------------------------------------------------------------- *
     *  6.  Decision logic when the filter chain is empty
     *  --------------------------------------------------------------------- */
    @Test
    public void testDecideReturnsNeutralWhenNoFilters() {
        ChainedModelFilter filter = new ChainedModelFilter(); // empty chain
        Model any = new Model();

        FilterReply reply = filter.decide(any);
        assertEquals("Empty filter chain must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /** --------------------------------------------------------------------- *
     *  7.  Order of filters – first non‑NEUTRAL reply wins
     *  --------------------------------------------------------------------- */
    @Test
    public void testFilterOrderPrecedenceAcceptBeforeDeny() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class)   // should ACCEPT DummyModel
                .deny(DummyModel.class);   // would DENY, but never reached

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("First ACCEPT should short‑circuit the chain", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testFilterOrderPrecedenceDenyBeforeAccept() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class)    // should DENY DummyModel
                .allow(DummyModel.class);  // never reached

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("First DENY should short‑circuit the chain", FilterReply.DENY, reply);
    }

    /** --------------------------------------------------------------------- *
     *  8.  Interaction of allowAll / denyAll with other filters
     *  --------------------------------------------------------------------- */
    @Test
    public void testDenyAllOverridesPreviousAllow() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class)   // would ACCEPT DummyModel
                .denyAll();                // forces DENY for everything

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("denyAll must override earlier allow", FilterReply.DENY, reply);
    }

    @Test
    public void testAllowAllOverridesPreviousDeny() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class)    // would DENY DummyModel
                .allowAll();               // forces ACCEPT for everything

        Model model = new DummyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("allowAll must override earlier deny", FilterReply.ACCEPT, reply);
    }

    /** --------------------------------------------------------------------- *
     *  9.  Edge case – passing {@code null} as the model argument
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll(); // any filter – the NPE originates from the filter implementation

        filter.decide(null);
    }

    /** --------------------------------------------------------------------- *
     * 10.  Edge case – passing {@code null} as the allowed/denied type
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAllowWithNullClassThrowsNPE() {
        // The AllowModelFilter constructor is expected to reject a null argument.
        new ChainedModelFilter().allow(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDenyWithNullClassThrowsNPE() {
        // The DenyModelFilter constructor is expected to reject a null argument.
        new ChainedModelFilter().deny(null);
    }
}
