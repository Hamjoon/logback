package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Collection;

import static org.junit.Assert.*;

/**
 * Tests for {@link SiftingAppenderBase#getAppenderTracker()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@link SiftingAppenderBase} has an additional abstract method {@code eventMarksEndOfLife(Object)}
 *       that must be implemented.</li>
 *   <li>The inner class {@code AppenderTracker} is not visible (it is package‑private in the
 *       version used for the kata), so the test cannot refer to it directly.</li>
 * </ul>
 *
 * This fixed version:
 * <ol>
 *   <li>Provides a concrete implementation of {@code eventMarksEndOfLife(Object)}.</li>
 *   <li>Exposes the tracker via a public helper method that returns {@code Object}.</li>
 *   <li>Uses reflection to interact with the tracker (checking that it is non‑null,
 *       that it is the same instance on repeated calls, and that it is initially empty).</li>
 * </ol>
 */
public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} that:
     * <ul>
     *   <li>Provides a dummy {@link Discriminator} returning a constant key.</li>
     *   <li>Builds a no‑op {@link Appender}.</li>
     *   <li>Implements the required {@code eventMarksEndOfLife} method.</li>
     *   <li>Exposes the protected {@code getAppenderTracker()} as a public method returning {@code Object}.</li>
     * </ul>
     */
    private static class ConcreteSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        public Discriminator<Object> getDiscriminator() {
            @SuppressWarnings("unchecked")
            Discriminator<Object> disc = Mockito.mock(Discriminator.class);
            Mockito.when(disc.getDiscriminatingValue(Mockito.any()))
                   .thenReturn("dummyKey");
            return disc;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * The abstract method introduced in newer Logback versions.
         * For the purpose of this test it can be a no‑op.
         */
        @Override
        protected void eventMarksEndOfLife(Object eventObject) {
            // no‑op
        }

        /**
         * Public accessor used by the test to obtain the tracker.
         */
        public Object getTrackerPublicly() {
            return super.getAppenderTracker();
        }
    }

    /**
     * Verifies that {@code getAppenderTracker()} returns a non‑null tracker,
     * that the same instance is returned on subsequent calls and that the
     * tracker is initially empty.
     */
    @Test
    public void testGetAppenderTracker() throws Exception {
        // Create the concrete appender
        ConcreteSiftingAppender appender = new ConcreteSiftingAppender();

        // Starting the appender triggers lazy creation of the tracker
        appender.start();

        // First retrieval – must be non‑null and of the expected inner type
        Object tracker1 = appender.getTrackerPublicly();
        assertNotNull("Tracker should not be null after start()", tracker1);
        assertTrue("Tracker should be an instance of the expected inner class",
                tracker1.getClass().getSimpleName().contains("AppenderTracker"));

        // The tracker should be empty before any appender is added
        Method getAllAppenders = tracker1.getClass()
                .getDeclaredMethod("getAllAppenders");
        @SuppressWarnings("unchecked")
        Collection<Object> allAppenders = (Collection<Object>) getAllAppenders.invoke(tracker1);
        assertEquals("Tracker should be empty initially", 0, allAppenders.size());

        // Subsequent retrieval – must return the same instance (identity)
        Object tracker2 = appender.getTrackerPublicly();
        assertSame("Repeated calls must return the same tracker instance",
                tracker1, tracker2);
    }
}
