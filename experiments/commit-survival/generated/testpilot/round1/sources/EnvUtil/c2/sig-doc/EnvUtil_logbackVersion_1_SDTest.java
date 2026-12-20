package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_logbackVersion_1_SDTest {

    @Test
    public void testLogbackVersion() {
        String version = EnvUtil.logbackVersion();
        assertThat(
                "logbackVersion should be null or a dot‑separated numeric version",
                version,
                Matchers.anyOf(
                        Matchers.nullValue(),
                        Matchers.matchesPattern("\\d+(\\.\\d+)*")
                )
        );
    }
}
