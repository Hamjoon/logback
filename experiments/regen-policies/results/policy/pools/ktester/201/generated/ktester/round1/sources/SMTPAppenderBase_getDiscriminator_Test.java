package ch.qos.logback.core.net;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getDiscriminator_Test {

    private TestSMTPAppender appender;

    /**
     * A minimal concrete implementation of the abstract class so that we can instantiate it.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for the test
        }
    }

    /**
     * Simple concrete {@link Discriminator} implementation used in several tests.
     */
    private static class MyDiscriminator implements Discriminator<String> {

        private final String name;

        MyDiscriminator() {
            this.name = "";
        }

        MyDiscriminator(String name) {
            this.name = name;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            return name;
        }

        @Override
        public String getKey() {
            return name;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped (if it was started) to release any resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getDiscriminator_returnsDefaultWhenNotSet() {
        // given – a freshly created appender (setUp already did this)
        // when
        Discriminator<String> disc = appender.getDiscriminator();
        // then
        assertNotNull(disc, "Discriminator should not be null by default");
        assertTrue(disc instanceof DefaultDiscriminator, "Default discriminator should be an instance of DefaultDiscriminator");
    }

    @Test
    void getDiscriminator_returnsDiscriminatorSetViaSetter() {
        // given
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);
        // when
        Discriminator<String> retrieved = appender.getDiscriminator();
        // then
        assertSame(mockDiscriminator, retrieved, "Getter should return the discriminator that was set via setDiscriminator");
    }

    @Test
    void getDiscriminator_returnsSameInstanceOnSuccessiveCalls() {
        // given – default discriminator already present
        Discriminator<String> first = appender.getDiscriminator();
        // when
        Discriminator<String> second = appender.getDiscriminator();
        // then
        assertSame(first, second, "Successive calls to getDiscriminator() must return the identical reference");
    }

    @Test
    void getDiscriminator_returnsCustomDiscriminatorSetViaSetter() {
        // given
        MyDiscriminator custom = new MyDiscriminator("custom");
        appender.setDiscriminator(custom);
        // when
        Discriminator<String> retrieved = appender.getDiscriminator();
        // then
        assertSame(custom, retrieved, "Getter should return the exact discriminator instance that was set");
    }

    @Test
    void getDiscriminator_multipleCallsReturnCustomDiscriminator() {
        // given
        MyDiscriminator custom = new MyDiscriminator("custom");
        appender.setDiscriminator(custom);
        // when / then – call three times and verify reference equality each time
        for (int i = 0; i < 3; i++) {
            Discriminator<String> d = appender.getDiscriminator();
            assertSame(custom, d, "All calls to getDiscriminator() must return the same custom instance");
        }
    }

    @Test
    void getDiscriminator_returnsNullWhenExplicitlySetToNull() {
        // given
        appender.setDiscriminator(null);
        // when
        Discriminator<String> disc = appender.getDiscriminator();
        // then
        assertNull(disc, "Getter should return null after the discriminator has been set to null");
    }

    @Test
    void getDiscriminator_returnsMostRecentlySetDiscriminator() {
        // given first discriminator
        MyDiscriminator first = new MyDiscriminator("first");
        appender.setDiscriminator(first);
        // when we replace it with a second one
        MyDiscriminator second = new MyDiscriminator("second");
        appender.setDiscriminator(second);
        // then the getter must return the second instance
        assertSame(second, appender.getDiscriminator(), "After replacement, getter should return the newest discriminator");
    }

    @Test
    void getDiscriminator_isUnchangedAfterStartAndStop() {
        // given a custom discriminator
        MyDiscriminator custom = new MyDiscriminator("lifecycle");
        appender.setDiscriminator(custom);
        // Minimal configuration required for start() to succeed without throwing.
        appender.setSMTPHost("localhost");
        appender.setSubject("test");
        // simple Layout implementation that returns a constant message
        appender.setLayout(new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return "msg";
            }
        });
        // when
        // may initialise internal resources
        appender.start();
        // stops the appender
        appender.stop();
        // then
        assertSame(custom, appender.getDiscriminator(), "Lifecycle methods must not alter the discriminator reference");
    }

    @Test
    void getDiscriminator_staysIntactWhenOtherPropertiesChange() {
        // given a custom discriminator
        MyDiscriminator custom = new MyDiscriminator("independent");
        appender.setDiscriminator(custom);
        // when we change unrelated properties
        appender.setSubject("Test Subject");
        appender.setSMTPHost("smtp.example.com");
        appender.setUsername("user");
        // then the discriminator reference must stay the same
        assertSame(custom, appender.getDiscriminator(), "Changing other properties must not affect the stored discriminator");
    }

    @Test
    void getDiscriminator_concurrentReadWriteDoesNotThrowAndReturnsLatest() throws Exception {
        // given initial discriminator
        MyDiscriminator initial = new MyDiscriminator("initial");
        appender.setDiscriminator(initial);
        // the discriminator we will set later from the main thread
        MyDiscriminator later = new MyDiscriminator("new");
        // a flag to stop the reader thread
        AtomicBoolean keepRunning = new AtomicBoolean(true);
        // a thread that continuously reads the discriminator
        Callable<Void> reader = () -> {
            while (keepRunning.get()) {
                // The call must never throw NPE or other exception
                Discriminator<String> d = appender.getDiscriminator();
                assertNotNull(d, "Discriminator should never be null during concurrent reads");
            }
            return null;
        };
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<Void> future = exec.submit(reader);
        // give the reader a moment to start
        Thread.sleep(50);
        // when: replace the discriminator
        appender.setDiscriminator(later);
        // allow some reads after the replacement
        Thread.sleep(50);
        // stop the reader
        keepRunning.set(false);
        // ensure the reader finishes cleanly
        future.get(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        // then: the final stored discriminator must be the one we set last
        assertSame(later, appender.getDiscriminator(), "After concurrent activity, getter must return the most recently set discriminator");
    }
}
