package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ChainedModelFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API signatures</li>
 *   <li>Basic behaviour of each public method</li>
 *   <li>Edge‑cases such as empty filter chain, null arguments and filter ordering</li>
 * </ul>
 */
public class ChainedModelFilterTest {

    /**
     * Simple concrete {@link Model} subclass used in the tests.
     */
    private static class TestModel extends Model {
        private final Class<? extends Model> type;

        TestModel(Class<? extends Model> type) {
            this.type = type;
        }

        @Override
        public String getTag() {
            return null;
        }

        @Override
        public void setTag(String tag) {
        }

        @Override
        public int getLineNumber() {
            return 0;
        }

        @Override
        public void setLineNumber(int lineNumber) {
        }

        @Override
        public java.util.List<Model> getSubModels() {
            return null;
        }

        @Override
        public void addSubModel(Model m) {
        }

        @Override
        public String getBodyText() {
            return null;
        }

        @Override
        public void addText(String bodytext) {
        }

        @Override
        public String idString() {
            return null;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted from the source)               */
    /* ---------------------------------------------------------------------- */
    // public static ChainedModelFilter newInstance()
    // public ChainedModelFilter allow(Class<? extends Model> allowedType)
    // public ChainedModelFilter deny(Class<? extends Model> allowedType)
    // public ChainedModelFilter denyAll()
    // public ChainedModelFilter allowAll()
    // public FilterReply decide(Model model)

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNewInstanceCreatesNonNullObject() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull("newInstance() must return a non‑null filter", filter);
    }

    @Test
    public void testEmptyChainReturnsNeutral() {
        ChainedModelFilter filter = new ChainedModelFilter();
        Model anyModel = new TestModel(TestModel.class);
        FilterReply reply = filter.decide(anyModel);
        assertEquals("An empty filter chain must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testAllowSpecificTypeAcceptsAllowedModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(TestModel.class);

        Model allowed = new TestModel(TestModel.class);
        FilterReply reply = filter.decide(allowed);
        assertEquals("Allowed type should be ACCEPTed", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testAllowSpecificTypeNeutralForOtherModel() {
        // Create a second concrete Model subclass
        class OtherModel extends Model {
            @Override public String getTag() { return null; }
            @Override public void setTag(String tag) {}
            @Override public int getLineNumber() { return 0; }
            @Override public void setLineNumber(int lineNumber) {}
            @Override public java.util.List<Model> getSubModels() { return null; }
            @Override public void addSubModel(Model m) {}
            @Override public String getBodyText() { return null; }
            @Override public void addText(String bodytext) {}
            @Override public String idString() { return null; }
        }

        ChainedModelFilter filter = new ChainedModelFilter()
                .allow(TestModel.class);

        Model other = new OtherModel();
        FilterReply reply = filter.decide(other);
        assertEquals("Non‑allowed type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDenySpecificTypeDeniesAllowedModel() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(TestModel.class);

        Model denied = new TestModel(TestModel.class);
        FilterReply reply = filter.decide(denied);
        assertEquals("Denied type should be DENYed", FilterReply.DENY, reply);
    }

    @Test
    public void testDenySpecificTypeNeutralForOtherModel() {
        class OtherModel extends Model {
            @Override public String getTag() { return null; }
            @Override public void setTag(String tag) {}
            @Override public int getLineNumber() { return 0; }
            @Override public void setLineNumber(int lineNumber) {}
            @Override public java.util.List<Model> getSubModels() { return null; }
            @Override public void addSubModel(Model m) {}
            @Override public String getBodyText() { return null; }
            @Override public void addText(String bodytext) {}
            @Override public String idString() { return null; }
        }

        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(TestModel.class);

        Model other = new OtherModel();
        FilterReply reply = filter.decide(other);
        assertEquals("Non‑denied type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testAllowAllAlwaysAccepts() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll();

        Model any = new TestModel(TestModel.class);
        assertEquals(FilterReply.ACCEPT, filter.decide(any));

        // Even if we add a later DENY filter, the first ACCEPT should win
        filter.deny(TestModel.class);
        assertEquals("First ACCEPT must short‑circuit the chain", FilterReply.ACCEPT, filter.decide(any));
    }

    @Test
    public void testDenyAllAlwaysDenies() {
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll();

        Model any = new TestModel(TestModel.class);
        assertEquals(FilterReply.DENY, filter.decide(any));

        // Adding an ALLOW after DENY must not change the result
        filter.allowAll();
        assertEquals("First DENY must short‑circuit the chain", FilterReply.DENY, filter.decide(any));
    }

    @Test
    public void testChainStopsAtFirstDecision() {
        // Chain: deny(TestModel) -> allowAll()
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(TestModel.class)
                .allowAll();

        Model model = new TestModel(TestModel.class);
        // The deny filter should fire first, returning DENY
        assertEquals(FilterReply.DENY, filter.decide(model));

        // Reverse order: allowAll() -> deny(TestModel)
        ChainedModelFilter reverse = new ChainedModelFilter()
                .allowAll()
                .deny(TestModel.class);

        // The allowAll filter decides first, so result must be ACCEPT
        assertEquals(FilterReply.ACCEPT, reverse.decide(model));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case / exception tests                                      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAllowNullClassThrowsNPE() {
        new ChainedModelFilter().allow(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDenyNullClassThrowsNPE() {
        new ChainedModelFilter().deny(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        // The underlying filter implementations (AllowModelFilter, DenyModelFilter, …)
        // are expected to reject a null model; the chain therefore propagates the NPE.
        new ChainedModelFilter()
                .allowAll()
                .decide(null);
    }
}
