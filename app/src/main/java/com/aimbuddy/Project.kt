package com.aimbuddy

/** Where the project lives on GitHub: the page the app links to, and the place it updates itself and its models from. */
object Project {
    const val OWNER = "1337Xcode"
    const val REPOSITORY = "AimBuddy"
    const val BRANCH = "master"

    const val URL = "https://github.com/$OWNER/$REPOSITORY"
    const val LICENSE_URL = "$URL/blob/$BRANCH/LICENSE"

    /** The guide to getting Shizuku running, for a phone that does not have it yet. */
    const val SHIZUKU_GUIDE_URL = "$URL/blob/$BRANCH/docs/ShizukuSetup.md"

    /**
     * KERNØX's own repository. Its model store carries the KERNØX names and its releases carry the
     * KERNØX APKs, so the app's store and update check do not offer the upstream AimBuddy files.
     */
    private const val KERNOX_OWNER = "vanzgraphicscreative-dot"
    private const val KERNOX_REPOSITORY = "kernox-aim"

    /** The project's published releases, which the app reads to see whether there is a newer version. */
    const val RELEASES_URL = "https://api.github.com/repos/$KERNOX_OWNER/$KERNOX_REPOSITORY/releases?per_page=10"

    /** The page of those releases, where a person downloads one by hand. */
    const val RELEASES_PAGE_URL = "https://github.com/$KERNOX_OWNER/$KERNOX_REPOSITORY/releases"

    /** Where the model store's files are served from: the KERNØX repository's `model` folder. */
    const val STORE_URL = "https://raw.githubusercontent.com/$KERNOX_OWNER/$KERNOX_REPOSITORY/$BRANCH/model"
}
