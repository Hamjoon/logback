package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ChainedModelFilterTest {

    /** Simple concrete Model subclasses to differentiate types. */
    public static class ModelA extends Model { }

    public static class ModelB extends Model { }

    public static class ModelC extends Model { }

    @Test
    public void testNewInstanceCreatesEmptyFilter() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull(filter);
        Model any = new ModelA();
        assertEquals(FilterReply.NEUTRAL, filter.decide(any));
    }

    @Test
    public void testAllowSpecificType() {
        ChainedModelFilter filter = new ChainedModelFilter().allow(ModelA.class);
        Model a = new ModelA();
        Model b = new ModelB();

        assertEquals(FilterReply.ACCEPT, filter.decide(a));
        assertEquals(FilterReply.NEUTRAL, filter.decide(b));
    }

    @Test
    public void testDenySpecificType() {
        ChainedModelFilter filter = new ChainedModelFilter().deny(ModelA.class);
        Model a = new ModelA();
        Model b = new ModelB();

        assertEquals(FilterReply.DENY, filter.decide(a));
        assertEquals(FilterReply.NEUTRAL, filter.decide(b));
    }

    @Test
    public void testAllowAll() {
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();
        Model a = new ModelA();
        Model b = new ModelB();
        Model c = new ModelC();

        assertEquals(FilterReply.ACCEPT, filter.decide(a));
        assertEquals(FilterReply.ACCEPT, filter.decide(b));
        assertEquals(FilterReply.ACCEPT, filter.decide(c));
    }

    @Test
    public void testDenyAll() {
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();
        Model a = new ModelA();
        Model b = new ModelB();

        assertEquals(FilterReply.DENY, filter.decide(a));
        assertEquals(FilterReply.DENY, filter.decide(b));
    }

    @Test
    public void testChainOrderPrecedence_AllowAllBeforeDeny() {
        // allowAll is evaluated first, so the later deny never gets a chance
        ChainedModelFilter filter = new ChainedModelFilter()
                .allowAll()
                .deny(ModelA.class);

        Model a = new ModelA();
        Model b = new ModelB();

        assertEquals(FilterReply.ACCEPT, filter.decide(a));
        assertEquals(FilterReply.ACCEPT, filter.decide(b));
    }

    @Test
    public void testChainOrderPrecedence_DenyAllBeforeAllow() {
        // denyAll is first, so subsequent allow is ignored
        ChainedModelFilter filter = new ChainedModelFilter()
                .denyAll()
                .allow(ModelA.class);

        Model a = new ModelA();
        Model b = new ModelB();

        assertEquals(FilterReply.DENY, filter.decide(a));
        assertEquals(FilterReply.DENY, filter.decide(b));
    }

    @Test
    public void testMultipleFiltersMixed() {
        // deny ModelA, then allow ModelB, finally allowAll
        ChainedModelFilter filter = new ChainedModelFilter()
                .deny(ModelA.class)
                .allow(ModelB.class)
                .allowAll(); // this will only be reached for ModelC

        Model a = new ModelA();
        Model b = new ModelB();
        Model c = new ModelC();

        assertEquals(FilterReply.DENY, filter.decide(a));      // first filter matches
        assertEquals(FilterReply.ACCEPT, filter.decide(b));    // second filter matches
        assertEquals(FilterReply.ACCEPT, filter.decide(c));    // reaches allowAll
    }

    @Test
    public void testFluentInterfaceReturnsSameInstance() {
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allow(ModelA.class);
        assertSame(filter, returned);
        returned = filter.deny(ModelB.class);
        assertSame(filter, returned);
        returned = filter.allowAll();
        assertSame(filter, returned);
        returned = filter.denyAll();
        assertSame(filter, returned);
    }
}
