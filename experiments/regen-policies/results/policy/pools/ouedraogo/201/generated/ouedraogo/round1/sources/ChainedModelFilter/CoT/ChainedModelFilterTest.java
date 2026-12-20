package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilterTest {

    /* --------------------------------------------------------------------- */
    /*  Public methods of ChainedModelFilter (extracted)                     */
    /* --------------------------------------------------------------------- */
    // public ChainedModelFilter()
    // public static ChainedModelFilter newInstance()
    // public ChainedModelFilter allow(Class<? extends Model> allowedType)
    // public ChainedModelFilter deny(Class<? extends Model> allowedType)
    // public ChainedModelFilter denyAll()
    // public ChainedModelFilter allowAll()
    // public FilterReply decide(Model model)

    /* --------------------------------------------------------------------- */
    /*  Helper model subclasses for type‑based testing                       */
    /* --------------------------------------------------------------------- */
    public static class MyModel extends Model { }
    public static class OtherModel extends Model { }

    /* --------------------------------------------------------------------- */
    /*  1. Basic construction & empty chain behavior                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNewInstanceIsNotNullAndReturnsNeutralWhenNoFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull("newInstance() should not return null", filter);

        Model model = new Model(); // plain Model instance
        FilterReply reply = filter.decide(model);
        assertEquals("With no filters the reply must be NEUTRAL",
                     FilterReply.NEUTRAL, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  2. allow(Class) – should produce ACCEPT for matching type            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAllowFilterAcceptsMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(MyModel.class);

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("Allow filter must ACCEPT a matching model",
                     FilterReply.ACCEPT, reply);
    }

    @Test
    public void testAllowFilterIsNeutralForNonMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(MyModel.class);

        Model model = new OtherModel();
        FilterReply reply = filter.decide(model);
        assertEquals("Allow filter must be NEUTRAL for a non‑matching model",
                     FilterReply.NEUTRAL, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  3. deny(Class) – should produce DENY for matching type               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDenyFilterDeniesMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(MyModel.class);

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("Deny filter must DENY a matching model",
                     FilterReply.DENY, reply);
    }

    @Test
    public void testDenyFilterIsNeutralForNonMatchingModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(MyModel.class);

        Model model = new OtherModel();
        FilterReply reply = filter.decide(model);
        assertEquals("Deny filter must be NEUTRAL for a non‑matching model",
                     FilterReply.NEUTRAL, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  4. denyAll – always returns DENY irrespective of later filters        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDenyAllShortCircuitsSubsequentFilters() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll()
                .allow(MyModel.class); // this would ACCEPT if it were evaluated

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("denyAll must cause an immediate DENY", FilterReply.DENY, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  5. allowAll – always returns ACCEPT irrespective of later filters    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAllowAllShortCircuitsSubsequentFilters() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll()
                .deny(MyModel.class); // this would DENY if it were evaluated

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("allowAll must cause an immediate ACCEPT", FilterReply.ACCEPT, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  6. Order of filters – first decisive filter wins                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFirstDecisiveFilterWins() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(MyModel.class)   // would ACCEPT
                .deny(MyModel.class);   // would DENY but never reached

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("First ACCEPT should win over later DENY", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testFirstDecisiveFilterWinsWhenDenyComesFirst() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(MyModel.class)    // would DENY
                .allow(MyModel.class);  // would ACCEPT but never reached

        Model model = new MyModel();
        FilterReply reply = filter.decide(model);
        assertEquals("First DENY should win over later ACCEPT", FilterReply.DENY, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  7. Edge case – null model argument                                    */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(MyModel.class);
        // The underlying AllowModelFilter will attempt to inspect the model,
        // which should result in a NullPointerException.
        filter.decide(null);
    }

    /* --------------------------------------------------------------------- */
    /*  8. Edge case – allow(null) and deny(null)                            */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAllowNullClassThrowsNPEWhenDeciding() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(null); // allowedType == null

        // Any call to decide will trigger the inner AllowModelFilter to
        // dereference the null class, causing NPE.
        filter.decide(new Model());
    }

    @Test(expected = NullPointerException.class)
    public void testDenyNullClassThrowsNPEWhenDeciding() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(null); // allowedType == null

        filter.decide(new Model());
    }

    /* --------------------------------------------------------------------- */
    /*  9. Chain with mixed neutral and decisive filters                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMixedChainEndsWithNeutralIfNoDecisive() {
        // allow(MyModel) will be NEUTRAL for OtherModel,
        // denyAll is not added, so chain ends without ACCEPT/DENY.
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(MyModel.class)
                .allowAll()   // will ACCEPT for any model, but we place it after allow()
                .denyAll();   // will DENY for any model, placed after allowAll

        // The order matters: allow(MyModel) -> allowAll -> denyAll
        // For OtherModel, first filter is NEUTRAL, second (allowAll) returns ACCEPT,
        // so overall result is ACCEPT.
        Model other = new OtherModel();
        FilterReply reply = filter.decide(other);
        assertEquals("allowAll should produce ACCEPT before denyAll is evaluated",
                     FilterReply.ACCEPT, reply);
    }

    /* --------------------------------------------------------------------- */
    /*  10. Verify that the builder methods return the same instance (fluent) */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFluentInterfaceReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter afterAllow = filter.allow(MyModel.class);
        ChainedModelFilter afterDeny = afterAllow.deny(OtherModel.class);
        ChainedModelFilter afterDenyAll = afterDeny.denyAll();

        assertSame("allow() must return the same instance for chaining", filter, afterAllow);
        assertSame("deny() must return the same instance for chaining", filter, afterDeny);
        assertSame("denyAll() must return the same instance for chaining", filter, afterDenyAll);
    }
}
