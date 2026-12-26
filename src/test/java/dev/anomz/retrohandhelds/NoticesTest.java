package dev.anomz.retrohandhelds;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Every bundled core has to be listed in THIRD-PARTY-NOTICES.md, with its source code and license. */
class NoticesTest {
    private static final Pattern LICENSE_LINK = Pattern.compile("\\]\\((licenses/[^)]+)\\)");
    private static final Pattern SOURCE_LINK = Pattern.compile("https://github\\.com/[^/]+/[^/]+/tree/[0-9a-f]{40}\\)");

    @Test
    void everyBundledCoreIsListed() throws IOException {
        List<String> notices = Files.readAllLines(Path.of("THIRD-PARTY-NOTICES.md"));
        try (Stream<Path> natives = Files.walk(Path.of("src/main/resources/natives"))) {
            List<String> cores = natives.map(path -> path.getFileName().toString())
                    .filter(name -> name.contains("_libretro."))
                    .map(name -> name.substring(0, name.indexOf("_libretro.")))
                    .distinct().toList();
            assertTrue(!cores.isEmpty(), "found the bundled cores");
            for (String core : cores) {
                String row = notices.stream().filter(line -> line.startsWith("|") && line.contains("| `" + core + "` |"))
                        .findFirst().orElse("");
                assertTrue(SOURCE_LINK.matcher(row).find(), core + " is listed with the commit it was built from");
                assertTrue(LICENSE_LINK.matcher(row).find(), core + " is listed with its license");
            }
        }
    }

    @Test
    void everyLinkedLicenseExists() throws IOException {
        Matcher links = LICENSE_LINK.matcher(Files.readString(Path.of("THIRD-PARTY-NOTICES.md")));
        while (links.find()) {
            assertTrue(Files.isRegularFile(Path.of(links.group(1))), links.group(1));
        }
    }
}
