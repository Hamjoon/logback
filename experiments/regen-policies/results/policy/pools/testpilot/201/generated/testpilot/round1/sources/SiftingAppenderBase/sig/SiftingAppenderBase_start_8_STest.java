package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SiftingAppenderBase#start()} method.
 */
public class SiftingAppenderBase_start_8_STest {

    @Test
    public void testStart() throws Exception {
        /* -------------------------------------------------
         * 1.  No discriminator configured → start must fail
         * ------------------------------------------------- */
        TestSiftingAppender appenderWithoutDisc = new TestSiftingAppender();
        appenderWithoutDisc.setSiftModel(new DummySiftModel());
        appenderWithoutDisc.start();

        // the appender must not be marked as started
        assertFalse("Appender should not be started when discriminator is missing",
                appenderWithoutDisc.isStarted());

        // an error status containing the word "discriminator" must have been added
        boolean hasDiscError = appenderWithoutDisc.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().toLowerCase().contains("discriminator"));
        assertTrue("Missing discriminator should generate an error status", hasDiscError);

        /* -------------------------------------------------
         * 2.  Proper configuration → start must succeed
         * ------------------------------------------------- */
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setDiscriminator(new DummyDiscriminator());
        DummySiftModel model = new DummySiftModel();
        appender.setSiftModel(model);
        appender.start();

        // the appender must be started
        assertTrue("Appender should be started when correctly configured", appender.isStarted());

        // the internal map must contain the key produced by the discriminator ("key")
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> map = (Map<String, Appender<Object>>)
                getDeclaredField(appender, "appenderMap");
        assertThat("Appender map must contain the discriminator key", map.keySet(),
                Matchers.hasItem("key"));

        // the concrete appender created for that key must also be started
        Appender<Object> concrete = map.get("key");
        assertNotNull("Concrete appender for key must exist", concrete);
        assertTrue("Concrete appender must be started", concrete.isStarted());
    }

    /* --------------------------------------------------------------------- *
     * Helper to read a private field declared in SiftingAppenderBase.
     * --------------------------------------------------------------------- */
    private static Object getDeclaredField(Object target, String fieldName) throws Exception {
        Field f = SiftingAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------- *
     * Minimal concrete subclass of SiftingAppenderBase used for testing.
     * --------------------------------------------------------------------- */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // delegate to the configured SiftModel
            return getSiftModel().buildAppender(discriminatingValue);
        }

        // expose the protected fields via simple setters
        @Override
        public void setDiscriminator(Discriminator<Object> discriminator) {
            super.setDiscriminator(discriminator);
        }

        public void setSiftModel(SiftModel<Object> model) {
            this.siftModel = model;
        }

        public SiftModel<Object> getSiftModel() {
            return this.siftModel;
        }
    }

    /* --------------------------------------------------------------------- *
     * Dummy discriminator that always returns the constant key "key".
     * --------------------------------------------------------------------- */
    private static class DummyDiscriminator implements Discriminator<Object> {
        @Override public String getDiscriminatingValue(Object event) { return "key"; }
        @Override public String getKey() { return "dummyKey"; }
        @Override public void setKey(String key) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) { /* no‑op */ }
        @Override public ch.qos.logback.core.Context getContext() { return null; }
    }

    /* --------------------------------------------------------------------- *
     * Dummy SiftModel that creates a very simple Appender for any key.
     * --------------------------------------------------------------------- */
    private static class DummySiftModel implements SiftModel<Object> {
        @Override
        public Appender<Object> buildAppender(String discriminatingValue) {
            TestAppender a = new TestAppender();
            a.setName("appender-" + discriminatingValue);
            return a;
        }
    }

    /* --------------------------------------------------------------------- *
     * Very small Appender implementation that does nothing on append.
     * --------------------------------------------------------------------- */
    private static class TestAppender extends AppenderBase<Object> {
        @Override protected void append(Object eventObject) { /* no‑op */ }
    }
}
