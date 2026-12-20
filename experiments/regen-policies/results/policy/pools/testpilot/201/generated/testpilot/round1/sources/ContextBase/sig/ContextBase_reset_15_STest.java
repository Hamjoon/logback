package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_STest {

    @Test
    public void testReset() {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate it with data.
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // a property
        ctx.putProperty("myKey", "myValue");
        assertEquals("myValue", ctx.getProperty("myKey"));

        // an object
        Object myObj = new Object();
        ctx.putObject("myObj", myObj);
        assertSame(myObj, ctx.getObject("myObj"));

        // a configuration listener
        ConfigurationEventListener cfgListener = Mockito.mock(ConfigurationEventListener.class);
        ctx.addConfigurationEventListener(cfgListener);
        assertThat(ctx.getConfigurationEventListenerList(), hasSize(1));

        // a LifeCycle component – we will verify that stop() is invoked.
        LifeCycle lc = Mockito.mock(LifeCycle.class);
        ctx.register(lc);
        assertThat(ctx.getLifeCycleObjects(), hasSize(1));

        // a status entry
        ctx.getStatusManager().add(new InfoStatus("test status", this));
        assertThat(ctx.getStatusManager().getCopyOfStatusList(), hasSize(greaterThan(0)));

        // a sequence number – advance it a few steps
        long seq1 = ctx.getNextSequenceNumber();
        long seq2 = ctx.getNextSequenceNumber();
        assertEquals(seq1 + 1, seq2);

        // ------------------------------------------------------------
        // Act – reset the context.
        // ------------------------------------------------------------
        ctx.reset();

        // ------------------------------------------------------------
        // Assert – everything should be cleared / re‑initialised.
        // ------------------------------------------------------------
        // properties cleared
        assertNull("property should be cleared after reset", ctx.getProperty("myKey"));

        // objects cleared
        assertNull("object should be cleared after reset", ctx.getObject("myObj"));

        // listeners cleared
        assertThat("configuration listeners should be cleared", ctx.getConfigurationEventListenerList(), is(empty()));

        // life‑cycle objects cleared and stop() invoked
        assertThat("life‑cycle objects list should be cleared", ctx.getLifeCycleObjects(), is(empty()));
        Mockito.verify(lc, Mockito.times(1)).stop();

        // status manager cleared
        StatusManager sm = ctx.getStatusManager();
        assertThat("status manager should contain no statuses after reset", sm.getCopyOfStatusList(), is(empty()));

        // sequence number generator reset (first call after reset should be 1)
        long firstSeqAfterReset = ctx.getNextSequenceNumber();
        assertEquals("sequence number generator should be reset to start from 1", 1L, firstSeqAfterReset);
    }
}
