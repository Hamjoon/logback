package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SizeAndTimeBasedRollingPolicy#start()}.
 */
public class SizeAndTimeBasedRollingPolicy_start_1_SBTest {

    /**
     * Subclass that captures calls to {@code addError} and {@code addInfo}.
     */
    static class TestPolicy extends SizeAndTimeBasedRollingPolicy<Object> {
        String errorMsg;
        String infoMsg;

        @Override
        protected void addError(String msg) {
            this.errorMsg = msg;
        }

        @Override
        protected void addInfo(String msg) {
            this.infoMsg = msg;
        }
    }

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1) maxFileSize not set → start should report an error
        // -------------------------------------------------
        TestPolicy p1 = new TestPolicy();
        p1.start();

        assertNotNull("An error must be reported when maxFileSize is null", p1.errorMsg);
        assertThat(p1.errorMsg, Matchers.containsString("maxFileSize property is mandatory"));

        // the triggering policy must remain unset
        java.lang.reflect.Field tpField = SizeAndTimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        tpField.setAccessible(true);
        assertNull("timeBasedFileNamingAndTriggeringPolicy must stay null when start aborts",
                tpField.get(p1));

        // -------------------------------------------------
        // 2) totalSizeCap smaller than maxFileSize → start should report an error
        // -------------------------------------------------
        TestPolicy p2 = new TestPolicy();
        p2.setMaxFileSize(FileSize.valueOf("10MB"));
        p2.setTotalSizeCap(FileSize.valueOf("5MB")); // smaller than maxFileSize
        p2.start();

        assertNotNull("An error must be reported when totalSizeCap < maxFileSize", p2.errorMsg);
        assertThat(p2.errorMsg, Matchers.containsString("totalSizeCap"));
        assertThat(p2.errorMsg, Matchers.containsString("maxFileSize"));

        // the triggering policy must still be unset
        assertNull("timeBasedFileNamingAndTriggeringPolicy must stay null when totalSizeCap is invalid",
                tpField.get(p2));
    }
}
