package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that {@code decide(null)} returns {@link FilterReply#ACCEPT}
     * and does not throw a {@link NullPointerException}.
     */
    @Test
    public void decideShouldAcceptWhenModelIsNull() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("AllowAllModelFilter must always return ACCEPT even for null",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a freshly created {@link Model} instance is accepted.
     */
    @Test
    public void decideShouldAcceptSimpleModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        Model simpleModel = new Model(); // default constructor
        simpleModel.setTag("simple");
        simpleModel.setLineNumber(10);
        simpleModel.addText("some text");

        FilterReply reply = filter.decide(simpleModel);
        assertSame("AllowAllModelFilter must accept a simple Model instance",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a model containing sub‑models is also accepted.
     */
    @Test
    public void decideShouldAcceptComplexModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        // Build a parent model
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(1);
        parent.addText("parent body");

        // Build a child model
        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(2);
        child.addText("child body");

        // Attach child to parent
        parent.addSubModel(child);

        // Verify that the filter still returns ACCEPT
        FilterReply reply = filter.decide(parent);
        assertSame("AllowAllModelFilter must accept a Model with sub‑models",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Repeated calls must consistently return the same {@link FilterReply}.
     */
    @Test
    public void decideShouldBeIdempotent() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertSame("AllowAllModelFilter must always return ACCEPT", FilterReply.ACCEPT, reply);
        }
    }
}
