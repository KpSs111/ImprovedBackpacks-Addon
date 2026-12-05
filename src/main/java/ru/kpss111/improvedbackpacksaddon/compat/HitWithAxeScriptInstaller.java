package ru.kpss111.improvedbackpacksaddon.compat;

import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public final class HitWithAxeScriptInstaller {
    private static final Logger LOGGER = LogManager.getLogger("ImprovedBackpacksAddon");
    private static final String RESOURCE_ROOT = "/assets/hitwithaxe/scripts/";
    private static final String PREVIOUS_DEFAULT_SCRIPT_GIT_BLOB_SHA1 =
            "0f0d63b6b5981ccb04851a72e36476f11e1c57d2";
    private static final File SCRIPT_DIRECTORY =
            new File(new File("scripts"), "HitWithAxe");
    private static final String[] OPTIONAL_MOD_SCRIPTS = {
            "plants2",
            "integrateddynamics",
            "thaumcraft",
            "thebetweenlands",
            "traverse",
            "randomthings",
            "natura",
            "rustic",
            "naturesaura",
            "biomesoplenty"
    };

    private HitWithAxeScriptInstaller() {
    }

    public static void install() {
        if (!Loader.isModLoaded("hitwithaxe")) {
            removeBundledScripts();
            return;
        }
        if (!Loader.isModLoaded("crafttweaker")) return;

        try {
            installDefaultScript();
            installOptionalScripts();
        } catch (IOException exception) {
            LOGGER.error("Could not install the bundled HitWithAxe CraftTweaker scripts", exception);
        }
    }

    /**
     * Removes only files that still match the add-on's bundled scripts.
     * User-edited scripts are deliberately retained.
     */
    private static void removeBundledScripts() {
        try {
            File defaultScript = new File(SCRIPT_DIRECTORY, "DefaultScript.zs");
            if (defaultScript.isFile()) {
                String hash = getGitBlobSha1(defaultScript);
                if (PREVIOUS_DEFAULT_SCRIPT_GIT_BLOB_SHA1.equals(hash)
                        || matchesResource(defaultScript, RESOURCE_ROOT + "DefaultScript.zs")) {
                    Files.deleteIfExists(defaultScript.toPath());
                    LOGGER.info("Removed obsolete bundled HitWithAxe script: {}", defaultScript.getPath());
                }
            }

            File optionalDirectory = new File(SCRIPT_DIRECTORY, "optional");
            for (String modId : OPTIONAL_MOD_SCRIPTS) {
                File script = new File(optionalDirectory, modId + ".zs");
                if (script.isFile()
                        && matchesResource(script, RESOURCE_ROOT + "optional/" + modId + ".zs")) {
                    Files.deleteIfExists(script.toPath());
                    LOGGER.info("Removed obsolete bundled HitWithAxe compatibility script: {}", script.getPath());
                }
            }

            deleteIfEmpty(optionalDirectory);
            deleteIfEmpty(SCRIPT_DIRECTORY);
        } catch (IOException exception) {
            LOGGER.error("Could not remove obsolete bundled HitWithAxe scripts", exception);
        }
    }

    private static void deleteIfEmpty(File directory) throws IOException {
        if (directory.isDirectory()) {
            String[] children = directory.list();
            if (children != null && children.length == 0) {
                Files.deleteIfExists(directory.toPath());
            }
        }
    }

    private static boolean matchesResource(File file, String resourcePath) throws IOException {
        try (InputStream input = HitWithAxeScriptInstaller.class.getResourceAsStream(resourcePath)) {
            if (input == null) return false;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
            return Arrays.equals(Files.readAllBytes(file.toPath()), output.toByteArray());
        }
    }

    private static void installDefaultScript() throws IOException {
        File target = new File(SCRIPT_DIRECTORY, "DefaultScript.zs");
        boolean replaceLegacyScript = false;

        if (target.isFile()) {
            String existingSha = getGitBlobSha1(target);
            if (!PREVIOUS_DEFAULT_SCRIPT_GIT_BLOB_SHA1.equals(existingSha)) {
                LOGGER.info("Keeping existing user-maintained HitWithAxe script: {}", target.getPath());
                return;
            }
            replaceLegacyScript = true;
            LOGGER.info("Updating the previous bundled HitWithAxe script to use optional-mod guards");
        }

        installResource(RESOURCE_ROOT + "DefaultScript.zs", target, replaceLegacyScript);
    }

    private static void installOptionalScripts() throws IOException {
        File optionalDirectory = new File(SCRIPT_DIRECTORY, "optional");
        for (String modId : OPTIONAL_MOD_SCRIPTS) {
            File target = new File(optionalDirectory, modId + ".zs");
            if (target.isFile()) continue;
            installResource(RESOURCE_ROOT + "optional/" + modId + ".zs", target, false);
        }
    }

    private static void installResource(String resourcePath, File target, boolean replaceExisting)
            throws IOException {
        try (InputStream input = HitWithAxeScriptInstaller.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                LOGGER.error("Bundled HitWithAxe script was not found inside the addon JAR: {}", resourcePath);
                return;
            }

            File directory = target.getParentFile();
            if (!directory.isDirectory() && !directory.mkdirs()) {
                throw new IOException("Could not create script directory: " + directory.getAbsolutePath());
            }

            if (replaceExisting) {
                Files.copy(input, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.copy(input, target.toPath());
            }
            LOGGER.info("Installed bundled HitWithAxe script for CraftTweaker: {}", target.getPath());
        }
    }

    private static String getGitBlobSha1(File file) throws IOException {
        byte[] content = Files.readAllBytes(file.toPath());
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            digest.update(("blob " + content.length).getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            byte[] hash = digest.digest();
            StringBuilder result = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                result.append(String.format("%02x", value & 0xff));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IOException("SHA-1 algorithm is not available", exception);
        }
    }
}
