package com.elevator.io;

import com.elevator.model.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RequestCsvTest {

    @TempDir
    Path tempDir;   // JUnit creates an empty folder for each test and deletes it after

    private Path fileWith(String content) throws Exception {
        Path file = tempDir.resolve("requests.csv");
        Files.writeString(file, content);
        return file;
    }

    @Test
    void writeThenReadGivesSameRequests() throws Exception {
        List<Request> original = List.of(
                new Request(1, 7.87, 0, 2),
                new Request(2, 9.0, 5, 1));
        Path file = tempDir.resolve("requests.csv");

        RequestCsv.write(original, file);
        List<Request> loaded = RequestCsv.read(file, 10);

        assertEquals(original.toString(), loaded.toString());
    }

    @Test
    void fileStartsWithHeader() throws Exception {
        Path file = tempDir.resolve("requests.csv");
        RequestCsv.write(List.of(new Request(1, 1.5, 0, 3)), file);

        List<String> lines = Files.readAllLines(file);
        assertEquals("id,time,src,dst", lines.get(0));
        assertEquals("1,1.5,0,3", lines.get(1));
    }

    @Test
    void emptyLinesAreIgnored() throws Exception {
        Path file = fileWith("id,time,src,dst\n\n1,2.0,0,4\n\n");
        assertEquals(1, RequestCsv.read(file, 10).size());
    }

    @Test
    void rejectsLineWithMissingValue() throws Exception {
        Path file = fileWith("id,time,src,dst\n1,2.0,0\n");
        assertThrows(IllegalArgumentException.class, () -> RequestCsv.read(file, 10));
    }

    @Test
    void rejectsFloorOutsideBuilding() throws Exception {
        Path file = fileWith("id,time,src,dst\n1,2.0,0,12\n");
        assertThrows(IllegalArgumentException.class, () -> RequestCsv.read(file, 10));
    }

    @Test
    void rejectsUnsortedTimes() throws Exception {
        Path file = fileWith("id,time,src,dst\n1,5.0,0,2\n2,3.0,1,2\n");
        assertThrows(IllegalArgumentException.class, () -> RequestCsv.read(file, 10));
    }

    @Test
    void rejectsTextInsteadOfNumber() throws Exception {
        Path file = fileWith("id,time,src,dst\n1,abc,0,2\n");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> RequestCsv.read(file, 10));
        assertTrue(e.getMessage().startsWith("line 2"));
    }
}