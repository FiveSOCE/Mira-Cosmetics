package gg.valkyria.cosmetics;
import java.nio.file.*;
import java.io.IOException;
public final class ValkyriaCosmeticsPlugin extends gg.mira.cosmetics.MiraCosmeticsPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraCosmetics");
        Path marker = target.resolve(".legacy-migration-complete");
        try {
            if (!Files.exists(marker) && Files.isDirectory(legacy)) {
                Path oldData = legacy.resolve("cosmetics.yml");
                Path newData = target.resolve("cosmetics.yml");
                if (Files.exists(oldData) && Files.exists(newData) && Files.mismatch(oldData, newData) != -1L) throw new IOException("Conflicting cosmetics data; reconcile before startup");
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) throw new IOException("Unexpected symbolic link in legacy data");
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
                Files.createDirectories(target);
                Files.writeString(marker, "Legacy migration complete\n", StandardOpenOption.CREATE_NEW);
            }
        } catch (IOException ex) {
            getLogger().severe("Legacy cosmetics migration failed: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        super.onEnable();
    }
}
