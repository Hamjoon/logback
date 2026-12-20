package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ContextUtil#addOrReplaceShutdownHook(ShutdownHook)}.
 */
public class ContextUtil_addOrReplaceShutdownHook_6_STest {

    @Test
    public void testAddOrReplaceShutdownHook() throws Exception {
        // -----------------------------------------------------------------
        // Prepare two mock hooks that have the *same* runtime class.
        // (Mockito creates proxies of the same class, therefore they are
        // considered the same type by ContextUtil.)
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        ShutdownHook hookA = Mockito.mock(ShutdownHook.class);
        Mockito.when(hookA.getContext()).thenReturn(mockContext);

        ShutdownHook hookB = Mockito.mock(ShutdownHook.class);
        Mockito.when(hookB.getContext()).thenReturn(mockContext);

        // -----------------------------------------------------------------
        // Instance of ContextUtil (the method is non‑static).
        // -----------------------------------------------------------------
        ContextUtil util = new ContextUtil();

        // -----------------------------------------------------------------
        // First addition – the internal set must contain hookA.
        // -----------------------------------------------------------------
        util.addOrReplaceShutdownHook(hookA);
        Set<ShutdownHook> hookSet = getShutdownHookSet();
        assertThat("set should contain the first hook", hookSet, Matchers.hasItem(hookA));
        assertEquals(1, hookSet.size());

        // -----------------------------------------------------------------
        // Second addition – same class, should replace hookA with hookB.
        // -----------------------------------------------------------------
        util.addOrReplaceShutdownHook(hookB);
        assertThat("set should no longer contain the first hook", hookSet, Matchers.not(Matchers.hasItem(hookA)));
        assertThat("set should contain the second hook", hookSet, Matchers.hasItem(hookB));
        assertEquals(1, hookSet.size());

        // -----------------------------------------------------------------
        // Add a third hook of a *different* concrete class – both must coexist.
        // -----------------------------------------------------------------
        ShutdownHook hookC = new ShutdownHook() {
            @Override
            public void run() {
                // no‑op
            }

            @Override
            public Context getContext() {
                return mockContext;
            }

            // ----- ContextAware methods (no‑op implementations) -----
            @Override
            public void setContext(Context context) { }

            @Override
            public void addError(String msg) { }

            @Override
            public void addError(String msg, Throwable ex) { }

            @Override
            public void addInfo(String msg) { }

            @Override
            public void addInfo(String msg, Throwable ex) { }

            @Override
            public void addWarn(String msg) { }

            @Override
            public void addWarn(String msg, Throwable ex) { }
        };
        util.addOrReplaceShutdownHook(hookC);
        assertEquals(2, hookSet.size());
        assertThat("set should contain both distinct hooks", hookSet, Matchers.hasItems(hookB, hookC));

        // -----------------------------------------------------------------
        // Clean up the static state so that other tests are not affected.
        // -----------------------------------------------------------------
        hookSet.clear();
    }

    /**
     * Uses reflection to obtain the private static {@code shutdownHooks}
     * field from {@link ContextUtil}.
     */
    @SuppressWarnings("unchecked")
    private static Set<ShutdownHook> getShutdownHookSet() throws Exception {
        Field f = ContextUtil.class.getDeclaredField("shutdownHooks");
        f.setAccessible(true);
        return (Set<ShutdownHook>) f.get(null);
    }
}
