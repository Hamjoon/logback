package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that a freshly created {@link Model} instance is always denied.
     */
    @Test
    public void testDecide_WithNewModel_ReturnsDeny() {
        Model model = new Model();               // simple, empty model
        DenyAllModelFilter filter = new DenyAllModelFilter();

        FilterReply reply = filter.decide(model);

        // The filter must always return DENY regardless of the model state
        assertThat("FilterReply should be DENY", reply, is(FilterReply.DENY));
        // also check that the same constant instance is returned
        assertSame("FilterReply should be the same constant", FilterReply.DENY, reply);
    }

    /**
     * Verify that a model with many fields populated is still denied.
     */
    @Test
    public void testDecide_WithPopulatedModel_ReturnsDeny() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(10);
        parent.addText("parent body");

        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(20);
        child1.addText("child1 body");

        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(30);
        child2.addText("child2 body");

        // Build a hierarchy
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Mark some state to ensure the filter does not inspect it
        parent.markAsHandled();
        child1.markAsSkipped();
        child2.deepMarkAsSkipped();

        DenyAllModelFilter filter = new DenyAllModelFilter();

        // Call decide on each model in the hierarchy
        assertThat(filter.decide(parent), is(FilterReply.DENY));
        assertThat(filter.decide(child1), is(FilterReply.DENY));
        assertThat(filter.decide(child2), is(FilterReply.DENY));
    }

    /**
     * Verify that calling {@code decide} multiple times yields the same result.
     */
    @Test
    public void testDecide_MultipleCalls_ConsistentResult() {
        Model model = new Model();
        model.setTag("repeat");
        model.setLineNumber(42);
        model.addText("repeat body");

        DenyAllModelFilter filter = new DenyAllModelFilter();

        for (int i = 0; i < 5; i++) {
            assertThat("Iteration " + i + " should return DENY",
                    filter.decide(model), is(FilterReply.DENY));
        }
    }

    /**
     * Verify that the filter returns {@code DENY} even when {@code null} is supplied.
     * The implementation does not guard against {@code null}, but it still returns the constant.
     */
    @Test
    public void testDecide_WithNullModel_ReturnsDeny() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // No NullPointerException should be thrown; the method simply returns DENY
        FilterReply reply = filter.decide(null);
        assertThat(reply, is(FilterReply.DENY));
    }

    /**
     * Basic type‑check: the filter must implement {@link ModelFilter}.
     */
    @Test
    public void testImplementsModelFilter() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter should implement ModelFilter",
                filter instanceof ModelFilter);
    }
}
