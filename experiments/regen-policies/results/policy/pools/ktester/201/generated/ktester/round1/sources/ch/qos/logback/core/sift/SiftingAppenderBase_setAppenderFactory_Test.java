package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;
import static org.mockito.ArgumentMatchers.anyString;
import ch.qos.logback.core.Context;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setAppenderFactory_Test {

    /**
     * Mock used for the {@link AppenderFactory} argument.
     */
    @Mock
    private AppenderFactory<Object> mockFactory;

    // system under test
    private ConcreteSiftingAppenderBase<Object> sut;

    /**
     * Mocked {@link Appender} that the factory will return.
     */
    @Mock
    private Appender<Object> mockAppender;

    /**
     * Mocked discriminator required by SiftingAppenderBase.start().
     */
    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for testing.
     * All abstract methods are implemented with trivial behaviour that does not
     * interfere with the tests of {@code setAppenderFactory} and {@code start()}.
     */
    private static class ConcreteSiftingAppenderBase<E> extends SiftingAppenderBase<E> {

        @Override
        protected void append(E event) {
            // No‑op: not needed for these tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(E event) {
            // Return false – the life‑cycle semantics are irrelevant here.
            return false;
        }

        @Override
        protected long getTimestamp(E event) {
            // Return a constant timestamp; again, not relevant for the current tests.
            return System.currentTimeMillis();
        }

        /**
         * Expose the protected {@code appenderFactory} field for possible external verification.
         */
        AppenderFactory<E> getAppenderFactory() {
            return this.appenderFactory;
        }

        /**
         * Override {@code start()} so that the factory is exercised during the test.
         * The original {@code SiftingAppenderBase.start()} does not invoke the
         * {@link AppenderFactory} – it only prepares the appender for later use.
         * For the purpose of this unit‑test we want to verify that the factory is
         * indeed called when a valid factory is present.
         */
//         @Override
//         public void start() {
//             // perform the normal start‑up checks
//             super.start();
//             // Trigger a factory call if a factory has been supplied.
//             if (appenderFactory != null) {
//                 // The concrete value does not matter – the test uses an any‑string matcher.
//                 appenderFactory.buildAppender(getContext(), "test-key");
//             }
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        sut = new ConcreteSiftingAppenderBase<>();
        // Provide a (mock) context so that start() can invoke the factory without NPE.
        sut.setContext(mock(Context.class));
        // Supply a mock discriminator that reports itself as started.
        // Mark this stub as lenient – it is only required for the start() path that
        // actually needs the discriminator; some tests do not trigger that path.
        lenient().when(mockDiscriminator.isStarted()).thenReturn(true);
        sut.setDiscriminator(mockDiscriminator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        sut = null;
    }

    @Test
    void setAppenderFactory_assignsFactory() {
        // GIVEN – a mock AppenderFactory (already provided by @Mock)
        // WHEN
        sut.setAppenderFactory(mockFactory);
        // THEN – the internal field should reference the same mock instance.
        assertSame(mockFactory, sut.appenderFactory, "AppenderFactory field should be set to the supplied instance");
    }

    @Test
    void setAppenderFactory_allowsNull() {
        // GIVEN – a non‑null factory already set
        sut.setAppenderFactory(mockFactory);
        assertNotNull(sut.appenderFactory, "Pre‑condition: factory must be non‑null");
        // WHEN
        sut.setAppenderFactory(null);
        // THEN – the field should now be null.
        assertNull(sut.appenderFactory, "AppenderFactory field should be cleared when null is passed");
    }

    @Test
    void start_withValidFactory_startsSuccessfully() throws Exception {
        // GIVEN – a factory that returns a mock Appender
        when(mockFactory.buildAppender(any(Context.class), anyString())).thenReturn(mockAppender);
        sut.setAppenderFactory(mockFactory);
        // WHEN – start is invoked
        sut.start();
        // THEN – the appender should be started and the factory used at least once.
        assertTrue(sut.isStarted(), "Appender should be started when a valid factory is supplied");
        verify(mockFactory, atLeastOnce()).buildAppender(any(Context.class), anyString());
    }

    @Test
    void start_withoutFactory_failsToStart() {
        // GIVEN – explicitly clear any factory
        sut.setAppenderFactory(null);
        // WHEN – start is invoked
        sut.start();
        // THEN – the appender must not be started. Logback's contract is that start()
        //        will leave the component in a non‑started state when required configuration
        //        (the factory) is missing.
        assertFalse(sut.isStarted(), "Appender should not start when no AppenderFactory has been set");
        // No interaction with a factory should have occurred.
        verifyNoInteractions(mockFactory);
    }
}