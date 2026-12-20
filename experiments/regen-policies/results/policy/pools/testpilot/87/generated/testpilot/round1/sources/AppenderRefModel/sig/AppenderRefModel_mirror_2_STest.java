package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AppenderRefModel#mirror(Model)}.
 */
public class AppenderRefModel_mirror_2_STest {

    /**
     * A thin wrapper that makes the protected {@code mirror} method accessible for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        void publicMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // --- arrange ---------------------------------------------------------
        // source model with known state
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("myAppender");
        source.setLevel("INFO");

        // target model with different initial state
        TestableAppenderRefModel target = new TestableAppenderRefModel();
        target.setRef("oldAppender");
        target.setLevel("DEBUG");

        // --- act -------------------------------------------------------------
        target.publicMirror(source);

        // --- assert ----------------------------------------------------------
        assertEquals("myAppender", target.getRef());
        assertEquals("INFO", target.getLevel());
    }
}
