package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleRuleStore_renamePathParts_7_SBTest {

    @Test
    public void testRenamePathParts() throws Exception {
        // Arrange – create a SimpleRuleStore with a Context (required by the constructor)
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // the map used inside SimpleRuleStore for renaming (field name from source)
        Map<String, String> renamingMap = new HashMap<>();
        renamingMap.put("oldPart", "newPart");

        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        mapField.set(store, renamingMap);

        // create an ElementPath representing "root/oldPart/leaf"
        List<String> originalParts = Arrays.asList("root", "oldPart", "leaf");
        ElementPath originalPath = new ElementPath(originalParts);

        // Act – invoke the method under test
        ElementPath renamedPath = store.renamePathParts(originalPath);

        // Assert – the returned ElementPath must contain the renamed part
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> resultParts = (List<String>) partListField.get(renamedPath);

        assertEquals(Arrays.asList("root", "newPart", "leaf"), resultParts);
    }
}
