package com.uxplima.hubpvp.adapter.outbound;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.uxmlib.config.HoconConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BlockRenameTest {

    @TempDir
    Path folder;

    private Path old() throws IOException {
        Path file = folder.resolve("config.conf");
        Files.writeString(file, """
                effects {
                  glow = false
                  hit-particle = "FLAME"
                  kill-sound = "entity.cat.ambient"
                }
                moments {
                  kill = ["[message] gotcha"]
                }
                """);
        return file;
    }

    @Test
    void theLookMovesToVisualsAndTheMomentsToEffects() throws IOException {
        Path file = old();

        assertThat(PluginSettings.bringUpToDate(file, getClass().getClassLoader()))
                .isTrue();

        HoconConfig config = HoconConfig.load(file);
        assertThat(config.nodeAt("moments").virtual()).isTrue();
        assertThat(config.getBoolean("visuals.glow", true)).isFalse();
        assertThat(config.getString("visuals.hit-particle", "")).isEqualTo("FLAME");
        assertThat(config.getList("effects.kill", String.class)).containsExactly("[message] gotcha");
        assertThat(config.nodeAt("effects", "glow").virtual()).isTrue();
    }

    @Test
    void theOldKillSoundStillJoinsTheKillList() throws IOException {
        Path file = old();
        PluginSettings.bringUpToDate(file, getClass().getClassLoader());

        assertThat(new PluginSettings(file).current().moments().of(Moment.KILL))
                .containsExactly("[message] gotcha", "[sound] entity.cat.ambient 1.0 1.0");
    }

    @Test
    void aFileOnTheNewNamesIsLeftAsItIs() throws IOException {
        Path file = folder.resolve("config.conf");
        Files.writeString(file, "visuals {\n  glow = false\n}\neffects {\n  kill = []\n}\n");

        PluginSettings.bringUpToDate(file, getClass().getClassLoader());

        HoconConfig config = HoconConfig.load(file);
        assertThat(config.getBoolean("visuals.glow", true)).isFalse();
        assertThat(config.getList("effects.kill", String.class)).isEmpty();
    }
}
