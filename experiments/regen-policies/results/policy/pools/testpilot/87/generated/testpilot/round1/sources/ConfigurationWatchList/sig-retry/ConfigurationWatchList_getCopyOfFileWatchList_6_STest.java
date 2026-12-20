package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#getCopyOfFileWatchList()}.
 * The test verifies that the method returns a *copy* of the internal
 * watch list – i.e. modifications to the returned list do not affect
 * the watch list held by the {@link ConfigurationWatchList} instance.
 */
public class ConfigurationWatchList_getCopyOfFileWatchList_6_STest {

    @Test
    public void testGetCopyOfFileWatchList() {
        // Arrange: create a watch list and add two files.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(new ContextBase()); // proper Context implementation

        File f1 = new File("test1.xml");
        File f2 = new File("test2.xml");

        // The public API to add files to the watch list is `add(File)`.
        watchList.add(f1);
        watchList.add(f2);

        // Act: obtain a copy of the internal list.
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert: the copy contains exactly the two files we added.
        assertThat(copy1, Matchers.hasSize(2));
        assertThat(copy1, Matchers.containsInAnyOrder(f1, f2));

        // Modify the returned list and ensure the internal state is unchanged.
        copy1.clear();

        // Obtain a second copy after the external modification.
        List<File> copy2 = watchList.getCopyOfFileWatchList();

        // The second copy must still contain the original two files.
        assertThat(copy2, Matchers.hasSize(2));
        assertThat(copy2, Matchers.containsInAnyOrder(f1, f2));

        // Also verify that the first copy is now empty, proving it is a distinct object.
        assertThat(copy1, Matchers.empty());
    }
}
