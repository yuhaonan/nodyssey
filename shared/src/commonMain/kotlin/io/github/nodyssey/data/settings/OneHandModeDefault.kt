package io.github.nodyssey.data.settings

/**
 * 单手模式 for a reader who has never touched the switch.
 *
 * On for Android, where the bar copies One UI and a reader expects it. Off on iPhone: no app there
 * opens with a third of the screen blank, so the band reads as a layout bug rather than as reach, and
 * the system's own answer to reach is Reachability, not a taller header.
 */
internal expect val oneHandModeDefault: Boolean
