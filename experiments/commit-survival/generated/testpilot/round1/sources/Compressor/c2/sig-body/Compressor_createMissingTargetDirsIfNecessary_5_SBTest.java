package ch.qos.logback.core.rolling.helper;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.Status;

import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.util.List;

import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import static org.powermock.api.mockito.PowerMockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest(FileUtil.class)
public class Compressor_createMissingTargetDirsIfNecessary_5_SBTest {

    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        // Arrange – a file whose parent directories do not exist
        File targetFile = new File("tmp/does/not/exist/target.log");

        // Mock the static FileUtil method to force a failure
        mockStatic(FileUtil.class);
        when(FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);

        // Create a concrete instance of the abstract Compressor
        Compressor compressor = new Compressor() {
            @Override
            public void compress(File src, File target) {
                // no‑op for this test
            }
        };

        // Attach a SimpleStatusManager to capture error statuses
        ContextBase context = new ContextBase();
        SimpleStatusManager statusManager = new SimpleStatusManager();
        context.setStatusManager(statusManager);
        compressor.setContext(context);

        // Act – invoke the method under test
        compressor.createMissingTargetDirsIfNecessary(targetFile);

        // Assert – verify that an ErrorStatus was added with the expected message
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statuses.size());
        assertTrue("Recorded status should be an ErrorStatus", statuses.get(0) instanceof ErrorStatus);
        assertThat(statuses.get(0).getMessage(),
                Matchers.containsString(targetFile.getAbsolutePath()));

        // Verify that the static helper was called once with the correct argument
        verifyStatic(FileUtil.class);
        FileUtil.createMissingParentDirectories(targetFile);
    }
}
