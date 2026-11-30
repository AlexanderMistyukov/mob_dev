package org.example.project.preferences

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.path

// На Android FileKit инициализируется автоматически
actual fun appDatabasesDirPath(): String = FileKit.databasesDir.path
