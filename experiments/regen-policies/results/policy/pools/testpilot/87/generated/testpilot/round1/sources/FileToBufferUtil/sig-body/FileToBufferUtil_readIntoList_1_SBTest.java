package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class FileToBufferUtil_readIntoList_1_SBTest {

    @Test
    public void testReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList("first line", "second line", "third line");

        // ---------- Regular file ----------
        Path regularPath = Files.createTempFile("regular", ".txt");
        Files.write(regularPath, expectedLines, StandardOpenOption.WRITE);
        File regularFile = regularPath.toFile();

        List<String> regularResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(regularFile, regularResult);
        assertThat("Regular file content should be read correctly", regularResult, Matchers.contains(expectedLines.toArray()));

        // ---------- GZipped file ----------
        Path gzPath = Files.createTempFile("gzipped", ".txt.gz");
        try (OutputStream fos = Files.newOutputStream(gzPath);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gos))) {
            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine();
            }
        }
        File gzFile = gzPath.toFile();

        List<String> gzResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(gzFile, gzResult);
        assertThat("GZipped file content should be read correctly", gzResult, Matchers.contains(expectedLines.toArray()));

        // ---------- ZIP file ----------
        Path zipPath = Files.createTempFile("zipped", ".txt.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry("inner.txt");
            zos.putNextEntry(entry);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos));
            for (String line : expectedLines) {
                writer.write(line);
                writer.newLine();
            }
            writer.flush(); // ensure all data is written before closing entry
            zos.closeEntry();
        }
        File zipFile = zipPath.toFile();

        List<String> zipResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipFile, zipResult);
        assertThat("ZIP file content should be read correctly", zipResult, Matchers.contains(expectedLines.toArray()));

        // Cleanup temporary files
        regularFile.delete();
        gzFile.delete();
        zipFile.delete();
    }
}
