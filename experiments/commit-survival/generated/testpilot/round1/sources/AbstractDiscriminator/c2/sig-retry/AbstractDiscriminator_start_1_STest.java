package ch.qos.logback.core.sift;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractDiscriminator#start()}.
 */
public class AbstractDiscriminator_start_1_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When a key is supplied the discriminator should start
        // -------------------------------------------------
        AbstractDiscriminator<String> withKey = new AbstractDiscriminator<String>() {
            private String key;

            @Override
            public String getKey() {
                return key;
            }

            @Override
            public void setKey(String key) {
                this.key = key;
            }

            @Override
            public String getDiscriminatingValue(String event) {
                // For the purpose of this test the actual value is irrelevant
                return null;
            }
        };
        withKey.setKey("myKey");
        withKey.start();

        assertTrue("Discriminator should be started when key is set", withKey.isStarted());

        // No error status should have been recorded
        assertThat("No error status expected when key is set",
                withKey.getStatusManager().getCopyOfStatusList(),
                Matchers.not(Matchers.hasItem(
                        Matchers.hasProperty("level", Matchers.equalTo(Status.ERROR)))));

        // -------------------------------------------------
        // 2) When no key is supplied the discriminator must not start
        //    and an error status should be added
        // -------------------------------------------------
        AbstractDiscriminator<String> withoutKey = new AbstractDiscriminator<String>() {
            private String key;

            @Override
            public String getKey() {
                return key;
            }

            @Override
            public void setKey(String key) {
                this.key = key;
            }

            @Override
            public String getDiscriminatingValue(String event) {
                return null;
            }
        };
        // Do NOT set a key
        withoutKey.start();

        assertFalse("Discriminator must not be started when key is missing", withoutKey.isStarted());

        boolean hasError = withoutKey.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);

        assertTrue("An error status should be recorded when key is missing", hasError);
    }
}
