package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The method is exercised via a small public wrapper subclass that simply
 * delegates to {@code super.mirror(that)}.
 */
public class TimestampModel_mirror_2_SBTest {

    /**
     * A thin wrapper that makes the protected {@code mirror} method
     * accessible for testing.
     */
    private static class TestableTimestampModel extends TimestampModel {
        /** expose the protected mirror method */
        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // ----- arrange -------------------------------------------------------
        // source model with distinct values
        TimestampModel source = new TimestampModel();
        source.setDatePattern("yyyy-MM-dd HH:mm:ss");
        source.setTimeReference("CURRENT");
        source.setScopeStr("someScope");

        // target model that will receive the mirrored state
        TestableTimestampModel target = new TestableTimestampModel();

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method via the wrapper
        target.invokeMirror(source);

        // ----- assert --------------------------------------------------------
        // the three fields defined in TimestampModel must be copied
        assertThat("datePattern should be mirrored",
                target.getDatePattern(),
                Matchers.equalTo(source.getDatePattern()));

        assertThat("timeReference should be mirrored",
                target.getTimeReference(),
                Matchers.equalTo(source.getTimeReference()));

        assertThat("scopeStr should be mirrored",
                target.getScopeStr(),
                Matchers.equalTo(source.getScopeStr()));
    }
}
