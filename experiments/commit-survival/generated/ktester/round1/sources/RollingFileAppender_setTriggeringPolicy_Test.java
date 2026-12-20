package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.io.File;
import ch.qos.logback.core.spi.LifeCycle;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setTriggeringPolicy_Test {

    private RollingFileAppender<Object> appender;

    /**
     * Minimal {@link TriggeringPolicy} implementation used in tests.
     */
    private static class DummyTriggeringPolicy implements TriggeringPolicy<Object>, LifeCycle {

        private boolean started = false;

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        // ----- LifeCycle ----------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * Minimal implementation that fulfills both {@link RollingPolicy} and
     * {@link TriggeringPolicy}. Extending {@link RollingPolicyBase} saves us from
     * implementing the many {@link ch.qos.logback.core.spi.ContextAware} methods.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase implements TriggeringPolicy<Object> {

        private final String name;

        DummyRollingPolicy() {
            this.name = "";
        }

        DummyRollingPolicy(String name) {
            this.name = name;
        }

        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        @Override
        public void rollover() {
            // no‑op
        }

        /**
         * Required by {@link RollingPolicyBase}.
         */
        @Override
        public String getActiveFileName() {
            // For the purpose of the tests the actual file name is irrelevant.
            return null;
        }

        @Override
        public String toString() {
            return "DummyRollingPolicy{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test
        appender = new RollingFileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Verify that a plain TriggeringPolicy (that does NOT implement RollingPolicy)
     * is stored correctly and does NOT affect the rollingPolicy reference.
     */
    @Test
    void setTriggeringPolicy_withSimplePolicy_setsOnlyTriggeringPolicy() {
        // given
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> simplePolicy = mock(TriggeringPolicy.class);
        // when
        appender.setTriggeringPolicy(simplePolicy);
        // then
        assertSame(simplePolicy, appender.getTriggeringPolicy(), "The triggeringPolicy should be the one that was set");
        assertNull(appender.getRollingPolicy(), "RollingPolicy should remain null when the policy does not implement RollingPolicy");
    }

    /**
     * Verify that when the provided policy also implements RollingPolicy,
     * both fields are updated accordingly.
     */
    @Test
    void setTriggeringPolicy_withRollingPolicy_setsBothFields() {
        // given: a mock that implements both interfaces
        RollingPolicy rollingPolicyMock = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> policyAsTrigger = (TriggeringPolicy<Object>) rollingPolicyMock;
        // when
        appender.setTriggeringPolicy(policyAsTrigger);
        // then
        assertSame(policyAsTrigger, appender.getTriggeringPolicy(), "The triggeringPolicy should be the one that was set");
        assertSame(rollingPolicyMock, appender.getRollingPolicy(), "When the policy implements RollingPolicy, rollingPolicy should be set to the same instance");
    }

    /**
     * Basic branching – null policy.
     * Passing {@code null} should clear the triggeringPolicy without touching
     * the rollingPolicy (which stays {@code null} if it was not set before).
     */
    @Test
    void setTriggeringPolicy_nullPolicy_clearsTriggeringPolicyOnly() {
        // when
        appender.setTriggeringPolicy(null);
        // then
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should be null after setting null");
        assertNull(appender.getRollingPolicy(), "RollingPolicy should remain null when no previous policy existed");
    }

    /**
     * Replace an existing rolling policy with a new one.
     */
    @Test
    void setTriggeringPolicy_replaceExistingRollingPolicy_updatesBothFields() {
        // given: an initial rolling policy
        DummyRollingPolicy oldPolicy = new DummyRollingPolicy("old");
        appender.setTriggeringPolicy(oldPolicy);
        assertSame(oldPolicy, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy must be the old instance");
        // when: a new rolling policy is supplied
        DummyRollingPolicy newPolicy = new DummyRollingPolicy("new");
        appender.setTriggeringPolicy(newPolicy);
        // then
        assertSame(newPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be replaced by the new instance");
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should also be replaced by the new instance");
    }

    /**
     * Preserve an existing rolling policy when a non‑rolling policy is supplied.
     */
    @Test
    void setTriggeringPolicy_preserveExistingRollingPolicy_whenNonRollingSupplied() {
        // given: a pre‑existing rolling policy
        DummyRollingPolicy preserved = new DummyRollingPolicy("preserved");
        appender.setTriggeringPolicy(preserved);
        assertSame(preserved, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy must be set to the preserved instance");
        // when: a plain triggering policy is set
        DummyTriggeringPolicy simple = new DummyTriggeringPolicy();
        appender.setTriggeringPolicy(simple);
        // then
        assertSame(simple, appender.getTriggeringPolicy(), "TriggeringPolicy should be updated to the simple policy");
        assertSame(preserved, appender.getRollingPolicy(), "RollingPolicy must stay unchanged");
    }

    /**
     * Idempotent call – setting the same {@link RollingPolicy} instance again.
     */
    @Test
    void setTriggeringPolicy_idempotentSameInstance_noSideEffects() {
        // given: an initial rolling policy
        DummyRollingPolicy singleton = new DummyRollingPolicy("singleton");
        appender.setTriggeringPolicy(singleton);
        // when: the same instance is set again
        appender.setTriggeringPolicy(singleton);
        // then
        assertSame(singleton, appender.getTriggeringPolicy(), "TriggeringPolicy should still reference the original instance");
        assertSame(singleton, appender.getRollingPolicy(), "RollingPolicy should still reference the original instance");
    }

    /**
     * Dynamic proxy that implements both {@link TriggeringPolicy} and
     * {@link RollingPolicy}. Both fields must receive the proxy reference.
     */
    @Test
    void setTriggeringPolicy_proxyImplementingBothInterfaces_setsBothFields() {
        // given: a proxy implementing both interfaces
        ClassLoader cl = RollingFileAppender.class.getClassLoader();
        Class<?>[] interfaces = new Class<?>[] { TriggeringPolicy.class, RollingPolicy.class };
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if ("isTriggeringEvent".equals(name)) {
                return false;
            }
            if ("rollover".equals(name)) {
                return null;
            }
            // ContextAware / LifeCycle methods are ignored for the proxy
            return null;
        };
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> proxyPolicy = (TriggeringPolicy<Object>) Proxy.newProxyInstance(cl, interfaces, handler);
        // when
        appender.setTriggeringPolicy(proxyPolicy);
        // then
        assertSame(proxyPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be the proxy instance");
        assertSame(proxyPolicy, appender.getRollingPolicy(), "RollingPolicy should also be the same proxy instance");
    }

    /**
     * Null after previous non‑null policies.
     * Only the triggeringPolicy should be cleared; rollingPolicy stays unchanged.
     */
    @Test
    void setTriggeringPolicy_nullAfterNonNullPolicies_clearsOnlyTriggeringPolicy() {
        // given: initial non‑null policies
        DummyTriggeringPolicy initialTrigger = new DummyTriggeringPolicy();
        DummyRollingPolicy initialRolling = new DummyRollingPolicy("keep");
        // sets only triggeringPolicy
        appender.setTriggeringPolicy(initialTrigger);
        // manually set the rollingPolicy (simulating prior setRollingPolicy call)
        appender.setRollingPolicy(initialRolling);
        // After setRollingPolicy, the appender's triggeringPolicy is replaced by the
        // rollingPolicy because DummyRollingPolicy also implements TriggeringPolicy.
        // This is the expected behaviour of RollingFileAppender.
        assertSame(initialRolling, appender.getTriggeringPolicy(), "Pre‑condition: triggeringPolicy must be the rolling policy after setRollingPolicy");
        assertSame(initialRolling, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy must be set");
        // when: null is supplied
        appender.setTriggeringPolicy(null);
        // then
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should be cleared");
        assertSame(initialRolling, appender.getRollingPolicy(), "RollingPolicy must remain unchanged");
    }
}
