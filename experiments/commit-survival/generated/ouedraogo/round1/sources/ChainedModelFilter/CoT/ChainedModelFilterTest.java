package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /*** ----------------------------------------------------------------------
     *  Helper model used only for type‑based filter tests
     *  ---------------------------------------------------------------------- */
    public static class DummyModel extends Model {
        // No extra behaviour – just a distinct concrete class
    }

    /*** ----------------------------------------------------------------------
     *  1.  Public method signatures extracted from ChainedModelFilter
     *  ---------------------------------------------------------------------- *
     *
     *  public ChainedModelFilter()
     *  public static ChainedModelFilter newInstance()
     *  public ChainedModelFilter allow(Class<? extends Model> allowedType)
     *  public ChainedModelFilter deny(Class<? extends Model> allowedType)
     *  public ChainedModelFilter denyAll()
     *  public ChainedModelFilter allowAll()
     *  public FilterReply decide(Model model)
     *
     */

    // -----------------------------------------------------------------------
    //  Basic sanity tests for the factory / fluent API
    // -----------------------------------------------------------------------

    @Test
    public void testNewInstanceCreatesDistinctObject() {
        ChainedModelFilter f1 = ChainedModelFilter.newInstance();
        ChainedModelFilter f2 = ChainedModelFilter.newInstance();
        assertNotNull(f1);
        assertNotNull(f2);
        assertNotSame("newInstance should return a fresh object each time", f1, f2);
    }

    @Test
    public void testFluentAllowReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allow(DummyModel.class);
        assertSame("allow() must return the same instance for fluent usage", filter, returned);
    }

    @Test
    public void testFluentDenyReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.deny(DummyModel.class);
        assertSame("deny() must return the same instance for fluent usage", filter, returned);
    }

    @Test
    public void testFluentAllowAllReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allowAll();
        assertSame("allowAll() must return the same instance for fluent usage", filter, returned);
    }

    @Test
    public void testFluentDenyAllReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.denyAll();
        assertSame("denyAll() must return the same instance for fluent usage", filter, returned);
    }

    // -----------------------------------------------------------------------
    //  Core decide() logic – empty chain
    // -----------------------------------------------------------------------

    @Test
    public void testDecideWithNoFiltersReturnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();
        Model anyModel = new Model();
        FilterReply reply = filter.decide(anyModel);
        assertEquals("When no filters are configured, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    // -----------------------------------------------------------------------
    //  Core decide() logic – custom filters via direct list manipulation
    //  (the test class lives in the same package, therefore it can access the
    //   package‑private `modelFilters` field.)
    // -----------------------------------------------------------------------

    @Test
    public void testDecideAcceptFirstFilterStopsIteration() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // first filter returns ACCEPT
        filter.modelFilters.add(new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                return FilterReply.ACCEPT;
            }
        });

        // second filter would return DENY – should never be consulted
        filter.modelFilters.add(new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                fail("Second filter must not be invoked after ACCEPT");
                return FilterReply.DENY; // unreachable
            }
        });

        FilterReply reply = filter.decide(new Model());
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideDenySecondFilterStopsAfterNeutralFirst() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // first filter returns NEUTRAL
        filter.modelFilters.add(new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                return FilterReply.NEUTRAL;
            }
        });

        // second filter returns DENY
        filter.modelFilters.add(new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                return FilterReply.DENY;
            }
        });

        // third filter would return ACCEPT – must not be called
        filter.modelFilters.add(new ModelFilter() {
            @Override
            public FilterReply decide(Model model) {
                fail("Third filter must not be invoked after DENY");
                return FilterReply.ACCEPT;
            }
        });

        FilterReply reply = filter.decide(new Model());
        assertEquals(FilterReply.DENY, reply);
    }

    @Test
    public void testDecideAllNeutralReturnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // three neutral filters
        for (int i = 0; i < 3; i++) {
            filter.modelFilters.add(model -> FilterReply.NEUTRAL);
        }

        FilterReply reply = filter.decide(new Model());
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // a filter that simply dereferences the model (to provoke NPE)
        filter.modelFilters.add(model -> {
            model.getTag(); // this will throw NPE because model is null
            return FilterReply.NEUTRAL;
        });

        filter.decide(null); // should throw NPE
    }

    @Test(expected = NullPointerException.class)
    public void testDecideWithNullFilterInChainThrowsNPE() {
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.modelFilters.add(null); // illegal entry

        filter.decide(new Model()); // invoking decide should hit NPE when iterating
    }

    // -----------------------------------------------------------------------
    //  Integration‑style tests using the real Allow/Deny filter implementations
    // -----------------------------------------------------------------------

    @Test
    public void testAllowFilterAcceptsAllowedType() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class); // adds an AllowModelFilter for DummyModel

        Model dummy = new DummyModel();
        Model generic = new Model();

        assertEquals("AllowModelFilter should ACCEPT a model of the allowed type",
                FilterReply.ACCEPT, filter.decide(dummy));

        assertEquals("AllowModelFilter should return NEUTRAL for other model types",
                FilterReply.NEUTRAL, filter.decide(generic));
    }

    @Test
    public void testDenyFilterRejectsDeniedType() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(DummyModel.class); // adds a DenyModelFilter for DummyModel

        Model dummy = new DummyModel();
        Model generic = new Model();

        assertEquals("DenyModelFilter should DENY a model of the denied type",
                FilterReply.DENY, filter.decide(dummy));

        assertEquals("DenyModelFilter should return NEUTRAL for other model types",
                FilterReply.NEUTRAL, filter.decide(generic));
    }

    @Test
    public void testAllowAllFilterAlwaysAccepts() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll(); // adds an AllowAllModelFilter

        assertEquals(FilterReply.ACCEPT, filter.decide(new Model()));
        assertEquals(FilterReply.ACCEPT, filter.decide(new DummyModel()));
    }

    @Test
    public void testDenyAllFilterAlwaysDenies() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll(); // adds a DenyAllModelFilter

        assertEquals(FilterReply.DENY, filter.decide(new Model()));
        assertEquals(FilterReply.DENY, filter.decide(new DummyModel()));
    }

    // -----------------------------------------------------------------------
    //  Combination tests – mixing real filters with custom ones
    // -----------------------------------------------------------------------

    @Test
    public void testMixedFiltersOrderMatters() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(DummyModel.class); // ACCEPT for DummyModel

        // Insert a custom DENY filter *before* the Allow filter
        filter.modelFilters.add(0, model -> FilterReply.DENY);

        // Even though the Allow filter would accept DummyModel,
        // the preceding DENY wins.
        assertEquals(FilterReply.DENY, filter.decide(new DummyModel()));
    }

    @Test
    public void testMixedFiltersNeutralThenAccept() {
        ChainedModelFilter filter = new ChainedModelFilter();

        // first filter neutral
        filter.modelFilters.add(model -> FilterReply.NEUTRAL);
        // second filter allowAll -> ACCEPT
        filter.modelFilters.add(new AllowAllModelFilter());

        assertEquals(FilterReply.ACCEPT, filter.decide(new Model()));
    }
}
