package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class OptionHelper_substVars_6_STest {

    @Test
    public void testSubstVars() throws ScanException {
        // Mock the two PropertyContainer arguments
        PropertyContainer pc0 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);

        // Values present only in pc0
        Mockito.when(pc0.getProperty("dir")).thenReturn("home");
        // Values present only in pc1
        Mockito.when(pc1.getProperty("file")).thenReturn("log.txt");
        // Variable present in both containers – pc0 should win
        Mockito.when(pc0.getProperty("override")).thenReturn("pc0val");
        Mockito.when(pc1.getProperty("override")).thenReturn("pc1val");
        // Missing variable – both containers return null
        Mockito.when(pc0.getProperty("missing")).thenReturn(null);
        Mockito.when(pc1.getProperty("missing")).thenReturn(null);

        // 1. Simple substitution using both containers
        String input1 = "path=${dir}/${file}";
        String expected1 = "path=home/log.txt";
        assertEquals(expected1, OptionHelper.substVars(input1, pc0, pc1));

        // 2. Override test – value from pc0 should be used even if pc1 also defines it
        String input2 = "${override}";
        String expected2 = "pc0val";
        assertEquals(expected2, OptionHelper.substVars(input2, pc0, pc1));

        // 3. Default value handling for a missing property
        String input3 = "${missing:-default}";
        String expected3 = "default";
        assertEquals(expected3, OptionHelper.substVars(input3, pc0, pc1));

        // 4. Combination of all features in a single string
        String input4 = "dir=${dir}, file=${file}, missing=${missing:-fallback}, over=${override}";
        String expected4 = "dir=home, file=log.txt, missing=fallback, over=pc0val";
        assertEquals(expected4, OptionHelper.substVars(input4, pc0, pc1));
    }
}
