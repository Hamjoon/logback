package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Tests for {@link ContextBase#reset()}.
 *
 * The original test accessed several package‑private members of {@link ContextBase}
 * directly (e.g. {@code getConfigurationEventListenerList()}, {@code getLifeCycleObjects()}
 * and {@code getNextSequenceNumber()}). Those members are not part of the public API,
 * therefore the compilation failed.  The fixed version uses reflection to reach the
 * internal state while keeping the original verification intent unchanged.
 */
public class ContextBase_reset_15_STest {

    /**
     * Helper to read a private field (or package‑private) from {@link ContextBase}.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = ContextBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Helper to invoke the (non‑public) {@code getNextSequenceNumber()} method.
     */
    private static long nextSeq(ContextBase ctx) throws Exception {
        Method m = ContextBase.class.getDeclaredMethod("getNextSequenceNumber");
        m.setAccessible(true);
        return (Long) m.invoke(ctx);
    }

    @Test
    public void testReset() throws Exception {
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
        List<ConfigurationEventListener> cfgListeners = getField(ctx, "configurationEventListenerList");
        assertThat(cfgListeners, hasSize(1));

        // a LifeCycle component – we will verify that stop() is invoked.
        LifeCycle lc = Mockito.mock(LifeCycle.class);
        ctx.register(lc);
        List<LifeCycle> lcObjects = getField(ctx, "lifeCycleObjects");
        assertThat(lcObjects, hasSize(1));

        // a status entry
        ctx.getStatusManager().add(new InfoStatus("test status", this));
        assertThat(ctx.getStatusManager().getCopyOfStatusList(), hasSize(greaterThan(0)));

        // a sequence number – advance it a few steps
        long seq1 = nextSeq(ctx);
        long seq2 = nextSeq(ctx);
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
        cfgListeners = getField(ctx, "configurationEventListenerList");
        assertThat("configuration listeners should be cleared", cfgListeners, is(empty()));

        // life‑cycle objects cleared and stop() invoked
        lcObjects = getField(ctx, "lifeCycleObjects");
        assertThat("life‑cycle objects list should be cleared", lcObjects, is(empty()));
        Mockito.verify(lc, Mockito.times(1)).stop();

        // status manager cleared
        StatusManager sm = ctx.getStatusManager();
        assertThat("status manager should contain no statuses after reset",
                sm.getCopyOfStatusList(), is(empty()));

        // sequence number generator reset (first call after reset should be 1)
        long firstSeqAfterReset = nextSeq(ctx);
        assertEquals("sequence number generator should be reset to start from 1",
                1L, firstSeqAfterReset);
    }
}
