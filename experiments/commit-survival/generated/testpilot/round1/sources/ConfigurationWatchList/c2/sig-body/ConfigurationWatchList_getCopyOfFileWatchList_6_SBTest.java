package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#getCopyOfFileWatchList()}.
 * The test verifies that the returned list is a *copy* of the internal
 * watch list – i.e. modifications to the returned list do not affect the
 * internal state of {@link ConfigurationWatchList}.
 */
public class ConfigurationWatchList_getCopyOfFileWatchList_6_SBTest {

    @Test
    public void testGetCopyOfFileWatchList() {
        // Arrange – create a mock ContextAwareBase (required by the constructor)
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);
        ConfigurationWatchList watchList = new ConfigurationWatchList(mockContext);

        // Add a couple of files to the watch list
        File fileA = new File("testA.xml");
        File fileB = new File("testB.xml");
        watchList.addFile(fileA);
        watchList.addFile(fileB);

        // Act – obtain a copy of the internal list
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert – the copy contains exactly the files we added
        assertThat(copy1, Matchers.hasSize(2));
        assertThat(copy1, Matchers.containsInAnyOrder(fileA, fileB));

        // Modify the returned copy
        copy1.clear();

        // Obtain a second copy to ensure the internal list was not altered
        List<File> copy2 = watchList.getCopyOfFileWatchList();

        // The second copy must still contain the original two files
        assertThat(copy2, Matchers.hasSize(2));
        assertThat(copy2, Matchers.containsInAnyOrder(fileA, fileB));

        // Additionally, verify that the first copy is a different instance
        // (i.e., not the same reference as the internal list)
        assertNotSame("The returned list should be a new instance", copy1, copy2);
    }
}
