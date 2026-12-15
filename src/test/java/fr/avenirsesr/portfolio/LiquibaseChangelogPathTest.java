package fr.avenirsesr.portfolio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Liquibase identifies an applied changeset by id, author and file path. The path depends on how
 * the changelog is read (Maven plugin: src/main/resources/..., service at startup:
 * BOOT-INF/classes/...), so every changelog pins it with logicalFilePath. Without it, a changeset
 * applied by one would be replayed by the other.
 */
class LiquibaseChangelogPathTest {

  private static final Path CHANGELOG_DIR = Path.of("src/main/resources/db/changelog");
  private static final Pattern ROOT_WITH_LOGICAL_PATH =
      Pattern.compile("<databaseChangeLog\\b[^>]*\\blogicalFilePath=\"[^\"]+\"");

  @Test
  void every_changelog_declares_its_logical_file_path() throws IOException {
    try (Stream<Path> files = Files.walk(CHANGELOG_DIR)) {
      List<Path> missing =
          files
              .filter(file -> file.toString().endsWith(".xml"))
              .filter(file -> !file.getFileName().toString().equals("db.changelog-master.xml"))
              .filter(file -> !ROOT_WITH_LOGICAL_PATH.matcher(read(file)).find())
              .toList();

      assertThat(missing)
          .as(
              "Add logicalFilePath=\"<path from the repository root>\" to <databaseChangeLog> in"
                  + " these changelogs")
          .isEmpty();
    }
  }

  private static String read(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
