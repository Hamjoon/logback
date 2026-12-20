package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminator_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<String> mockDiscriminator;

    /**
     * Minimal concrete implementation used only for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return 0L;
        }
    }

    /**
     * Simple {@link Discriminator} implementation used in the tests.
     */
    private static class TestDiscriminator implements Discriminator<String> {

        private final String name;

        TestDiscriminator() {
            this.name = "";
        }

        TestDiscriminator(String name) {
            this.name = name;
        }

        // The @Override annotations are removed because the compiler in this
        // environment does not recognise the methods as overriding those in
        // the Discriminator interface.
        public String getDiscriminatingValue(String event) {
            return name;
        }

        public String getKey() {
            return name;
        }

        public void start() {
            // no‑op
        }

        public void stop() {
            // no‑op
        }

        public boolean isStarted() {
            return true;
        }

        public boolean isStopped() {
            return false;
        }

        public void setContext(Context context) {
            // no‑op
        }

        public Context getContext() {
            return null;
        }
    }

    /**
     * Simple {@link AppenderFactory} implementation – only needed to compile the test.
     */
    private static class TestAppenderFactory implements AppenderFactory<String> {

        // The @Override annotations are removed for the same reason as above.
        public Appender<String> buildAppender(Context context, String discriminatingValue) {
            return null;
        }

        public void start() {
            // no‑op
        }

        public void stop() {
            // no‑op
        }

        public boolean isStarted() {
            return true;
        }

        public void setContext(Context context) {
            // no‑op
        }

        public Context getContext() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // The appender is not started; we only need the getter/setter behaviour.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getDiscriminator_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no discriminator set
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null before it is set");
    }

    @Test
    void getDiscriminator_returnsSameInstanceThatWasSet() {
        // Given:
        appender.setDiscriminator(mockDiscriminator);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertNotNull(result, "Discriminator should not be null after being set");
        assertSame(mockDiscriminator, result, "getDiscriminator should return the exact instance set via setDiscriminator");
    }

    @Test
    void getDiscriminator_secondSetOverridesFirst() {
        // Given: first discriminator set
        TestDiscriminator first = new TestDiscriminator("first");
        appender.setDiscriminator(first);
        // And: second discriminator set
        TestDiscriminator second = new TestDiscriminator("second");
        appender.setDiscriminator(second);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then: the second instance overwrites the first
        assertSame(second, result, "The most recently set discriminator should be returned");
    }

    @Test
    void setDiscriminator_nullExplicit_onFreshAppender_returnsNull() {
        // When: explicitly set null
        appender.setDiscriminator(null);
        // Then:
        assertNull(appender.getDiscriminator(), "Discriminator should be null after setting null on a fresh appender");
    }

    @Test
    void setDiscriminator_nullExplicit_overwritesExisting() {
        // Given: a non‑null discriminator already set
        TestDiscriminator first = new TestDiscriminator("first");
        appender.setDiscriminator(first);
        // When: set null
        appender.setDiscriminator(null);
        // Then:
        assertNull(appender.getDiscriminator(), "Discriminator should be cleared after setting null");
    }

    @Test
    void getDiscriminator_unchangedAfterOtherSetters() {
        // Given: a discriminator is set
        TestDiscriminator discriminator = new TestDiscriminator("alpha");
        appender.setDiscriminator(discriminator);
        // When: other mutators are invoked
        appender.setAppenderFactory(new TestAppenderFactory());
        // 5 seconds
        appender.setTimeout(new Duration(5000));
        appender.setMaxAppenderCount(10);
        appender.setSiftModel(new SiftModel());
        // Then: the original discriminator must remain unchanged
        assertSame(discriminator, appender.getDiscriminator(), "Other setters must not affect the stored discriminator");
    }

    @Test
    void getDiscriminator_identityCheck() {
        // Given:
        TestDiscriminator discriminator = new TestDiscriminator("beta");
        appender.setDiscriminator(discriminator);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then: verify object identity (==)
        assertSame(discriminator, result, "Returned discriminator must be the exact same instance (identity check)");
    }

    @Test
    void getDiscriminator_afterStartStopLifecycle() {
        // Given: a discriminator set before lifecycle
        TestDiscriminator discriminator = new TestDiscriminator("gamma");
        appender.setDiscriminator(discriminator);
        // When: start then stop the appender
        appender.start();
        appender.stop();
        // Then: discriminator must be unchanged
        assertSame(discriminator, appender.getDiscriminator(), "Lifecycle operations must not modify the discriminator");
    }
}
