package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /** Simple concrete subclass of {@link Model} used for class‑identity tests. */
    private static class DummyModel extends Model {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void shouldDenyWhenModelClassExactlyMatchesDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        assertEquals("When the model class equals the denied type the filter must return DENY",
                FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void shouldReturnNeutralWhenModelClassDoesNotMatchDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new DummyModel(); // a different runtime class

        assertEquals("A model whose class differs from the denied type must yield NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void shouldDenyWhenDeniedTypeIsASubclassAndModelIsThatExactSubclass() {
        DenyModelFilter filter = new DenyModelFilter(DummyModel.class);
        Model model = new DummyModel();

        assertEquals("Exact match with a subclass type must be denied",
                FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void shouldReturnNeutralWhenDeniedTypeIsSubclassButModelIsBaseClass() {
        DenyModelFilter filter = new DenyModelFilter(DummyModel.class);
        Model model = new Model();

        assertEquals("Base Model instance must be NEUTRAL when a subclass is denied",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void shouldReturnNeutralWhenDeniedModelTypeIsNull() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();

        assertEquals("A null deniedModelType results in NEUTRAL for any model",
                FilterReply.NEUTRAL, filter.decide(model));
    }

    @Test
    public void shouldThrowNullPointerExceptionWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        try {
            filter.decide(null);
            fail("Expected NullPointerException because the implementation dereferences model without a null‑check");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
