stonecutter active "26.2"

// Shared preprocessor parameters and replacements.
// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    constants["release"] = true

    replacements {
        // ResourceLocation was renamed to Identifier in 1.21.11.
        string(current.parsed < "1.21.11") {
            replace("Identifier", "ResourceLocation")
        }
    }
}
