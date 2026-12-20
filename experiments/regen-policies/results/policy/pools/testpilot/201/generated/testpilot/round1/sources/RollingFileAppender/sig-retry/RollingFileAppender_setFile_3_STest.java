package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_STest {

    /**
     * A minimal {@link RollingPolicy} implementation that does nothing.
     * It satisfies the contract required by {@link RollingFileAppender#setFile(String)}
     * without pulling in any of Logback's complex rolling‑policy machinery.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            // Returning {@code null} is acceptable for the purposes of this test.
            return null;
        }

        @Override
        public void rollover() {
            // no‑op
        }
    }

    @Test
    public void testSetFile() throws Exception {
        // Arrange: create a fresh appender and give it a context (required by Logback components)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Attach a dummy rolling policy so that setFile() does not hit a NPE.
        DummyRollingPolicy dummyPolicy = new DummyRollingPolicy();
        dummyPolicy.setContext(appender.getContext());
        dummyPolicy.setParent(appender);
        appender.setRollingPolicy(dummyPolicy);
        dummyPolicy.start();

        // Act: set the file name
        String expectedFile = "target/test-rolling-file.log";
        appender.setFile(expectedFile);

        // Assert 1: the public getter returns the same value
        assertEquals(
                "The file name reported by getFile() should match the one set via setFile()",
                expectedFile,
                appender.getFile()
        );

        // Assert 2: the internal FileNamePattern is also initialised with the same pattern
        Field fnpField = RollingFileAppender.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        FileNamePattern fnp = (FileNamePattern) fnpField.get(appender);
        assertNotNull("fileNamePattern should be initialised after setFile()", fnp);
        assertThat(
                "The pattern inside FileNamePattern should match the file name supplied",
                fnp.getPattern(),
                Matchers.equalTo(expectedFile)
        );
    }
}
