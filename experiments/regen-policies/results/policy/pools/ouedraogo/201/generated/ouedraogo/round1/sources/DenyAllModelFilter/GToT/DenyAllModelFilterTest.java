package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Basic use‑case: a plain, empty Model instance.
     */
    @Test
    public void basicDecideReturnsDeny() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();               // empty model
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.DENY, reply);
    }

    /**
     * Edge case – null argument. The implementation must not dereference the argument,
     * therefore it should simply return DENY without throwing NPE.
     */
    @Test
    public void decideReturnsDenyWhenModelIsNull() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.DENY, reply);
    }

    /**
     * Edge case – model is marked as skipped. The filter must still deny it.
     */
    @Test
    public void decideReturnsDenyForSkippedModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.markAsSkipped();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.DENY, reply);
    }

    /**
     * Edge case – model is marked as handled. The filter must still deny it.
     */
    @Test
    public void decideReturnsDenyForHandledModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.markAsHandled();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.DENY, reply);
    }

    /**
     * Edge case – model contains sub‑models. The hierarchy must not affect the result.
     */
    @Test
    public void decideReturnsDenyForModelWithSubModels() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        parent.addSubModel(child1);
        parent.addSubModel(child2);
        FilterReply reply = filter.decide(parent);
        assertEquals(FilterReply.DENY, reply);
    }

    /**
     * Edge case – model with custom tag, line number and body text.
     */
    @Test
    public void decideReturnsDenyForModelWithCustomProperties() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.setTag("custom-tag");
        model.setLineNumber(123);
        model.addText("some body text");
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.DENY, reply);
    }
}
