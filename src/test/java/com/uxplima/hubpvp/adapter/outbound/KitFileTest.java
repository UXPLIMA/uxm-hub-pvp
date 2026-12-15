package com.uxplima.hubpvp.adapter.outbound;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import com.uxplima.uxmlib.config.HoconConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KitFileTest {

    @TempDir
    Path folder;

    private Path old() throws IOException {
        Path file = folder.resolve("config.conf");
        Files.writeString(file, """
                language {
                  default = "tr"
                }

                # My kit, lighter than the shipped one.
                kit {
                  weapon-slot = 1
                }

                respawn {
                  instant = false
                }
                """);
        return file;
    }

    @Test
    void theKitMovesWithItsCommentAndTheRestStays() throws IOException {
        Path file = old();

        assertThat(PluginSettings.moveKit(file)).isTrue();

        String kit = Files.readString(folder.resolve(PluginSettings.KIT_FILE));
        assertThat(kit).contains("# My kit, lighter than the shipped one.");
        assertThat(HoconConfig.load(folder.resolve(PluginSettings.KIT_FILE)).getInt("kit.weapon-slot", 0))
                .isEqualTo(1);
        HoconConfig config = HoconConfig.load(file);
        assertThat(config.nodeAt("kit").virtual()).isTrue();
        assertThat(config.getString("language.default", "")).isEqualTo("tr");
        assertThat(config.getBoolean("respawn.instant", true)).isFalse();
        assertThat(Files.readString(file)).doesNotContain("My kit");
    }

    @Test
    void aKitFileThatIsThereIsLeftAlone() throws IOException {
        Path file = old();
        Path kit = folder.resolve(PluginSettings.KIT_FILE);
        Files.writeString(kit, "kit { weapon-slot = 4 }\n");

        assertThat(PluginSettings.moveKit(file)).isFalse();

        assertThat(Files.readString(kit)).isEqualTo("kit { weapon-slot = 4 }\n");
        assertThat(HoconConfig.load(file).nodeAt("kit").virtual()).isFalse();
    }

    @Test
    void theShippedConfigHasNoKitAndTheShippedKitFileHasOne() throws IOException {
        Path config = folder.resolve("config.conf");
        Path kit = folder.resolve(PluginSettings.KIT_FILE);
        try (var in = getClass().getResourceAsStream("/config.conf")) {
            Files.write(config, Objects.requireNonNull(in, "config.conf").readAllBytes());
        }
        try (var in = getClass().getResourceAsStream("/kit.conf")) {
            Files.write(kit, Objects.requireNonNull(in, "kit.conf").readAllBytes());
        }

        assertThat(HoconConfig.load(config).nodeAt("kit").virtual()).isTrue();
        assertThat(HoconConfig.load(kit).nodeAt("kit", "weapon").virtual()).isFalse();
    }
}
