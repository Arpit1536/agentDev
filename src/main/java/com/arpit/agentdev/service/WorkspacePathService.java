
package com.arpit.agentdev.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Service
public class WorkspacePathService {

    private final Path workspaceRoot;

    // Constructor injection
    public WorkspacePathService(
            @Value("${agentdev.workspace.root}") String workspaceRoot
    ) {
        // 1. Initialize the root workspace directory
        this.workspaceRoot = Path.of(workspaceRoot)
                .toAbsolutePath()
                .normalize();
    }

    // 2. Create a workspace directory for a project
    public String createWorkspace(String projectName) {

        // 2.1 Validate project name
        if (projectName == null || projectName.isBlank()) {
            throw new IllegalArgumentException(
                    "Project name cannot be empty"
            );
        }

        // 2.2 Sanitize project name before using it as a folder name
        String folderName = sanitizeFolderName(projectName);

        // 2.3 Resolve the project folder inside the workspace root
        Path projectPath = workspaceRoot
                .resolve(folderName)
                .normalize();

        // 2.4 Prevent path traversal outside the workspace root
        if (!projectPath.startsWith(workspaceRoot)
                || projectPath.equals(workspaceRoot)) {
            throw new IllegalArgumentException(
                    "Invalid project workspace path"
            );
        }

        // 2.5 Create the directory if it does not exist
        try {
            Files.createDirectories(projectPath);

            return projectPath.toString();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not create project workspace",
                    exception
            );
        }
    }

    // 3. Sanitize project name for safe filesystem usage
    private String sanitizeFolderName(String projectName) {

        String folderName = projectName.trim()
                .replaceAll("[<>:\"/\\\\|?*]", "")
                .replaceAll("[. ]+$", "")
                .replaceAll("\\s+", "-");

        // 3.1 Reject invalid folder names
        if (folderName.isBlank()
                || folderName.equals(".")
                || folderName.equals("..")) {
            throw new IllegalArgumentException(
                    "Project name cannot be used as a folder name"
            );
        }

        // 3.2 Handle Windows reserved device names
        String reservedName = folderName
                .split("\\.")[0]
                .toUpperCase(Locale.ROOT);

        if (reservedName.matches(
                "CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"
        )) {
            folderName = "_" + folderName;
        }

        return folderName;
    }
}
