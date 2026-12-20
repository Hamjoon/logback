package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class FilterTest {

    /**
     * Simple concrete implementation of the abstract {@link Filter} class.
     * It returns {@link FilterReply#ACCEPT} for any non‑null event and
     * {@link FilterReply#DENY} for a {@code null} event.
     */
    private static class StringFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            return (event == null) ? FilterReply.DENY : FilterReply.ACCEPT;
        }
    }

    @Test
    public void testDefaultState() {
        StringFilter filter = new StringFilter();

        // By default a filter has not been started
        assertFalse("Filter should not be started initially", filter.isStarted());

        // The default name is null
        assertNull("Filter name should be null initially", filter.getName());
    }

    @Test
    public void testLifecycleStartStop() {
        StringFilter filter = new StringFilter();

        // start once
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // start again – state must stay true
        filter.start();
        assertTrue("Filter should remain started after a second start()", filter.isStarted());

        // stop once
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());

        // stop again – state must stay false
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }

    @Test
    public void testNameGetterSetter() {
        StringFilter filter = new StringFilter();

        // set a name and verify
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        // change the name
        filter.setName("anotherName");
        assertEquals("anotherName", filter.getName());

        // set to null and verify
        filter.setName(null);
        assertNull(filter.getName());
    }

    @Test
    public void testDecideBehaviour() {
        StringFilter filter = new StringFilter();

        // Non‑null event must be ACCEPTed
        assertEquals("Non‑null event should be ACCEPTed",
                FilterReply.ACCEPT, filter.decide("some event"));

        // Null event must be DENYed
        assertEquals("Null event should be DENYed",
                FilterReply.DENY, filter.decide(null));
    }

    @Test
    public void testInheritedInterfaces() {
        StringFilter filter = new StringFilter();

        // Verify that the filter implements LifeCycle
        assertTrue("Filter should implement LifeCycle", filter instanceof LifeCycle);

        // Verify that the filter implements ContextAware (via ContextAwareBase)
        assertTrue("Filter should be a ContextAware", filter instanceof ch.qos.logback.core.spi.ContextAware);
    }
}
