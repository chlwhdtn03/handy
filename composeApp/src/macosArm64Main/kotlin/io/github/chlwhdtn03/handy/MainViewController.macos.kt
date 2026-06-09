package io.github.chlwhdtn03.handy

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.AppKit.NSApplication
import platform.AppKit.NSColor
import platform.AppKit.NSScreen
import platform.AppKit.NSWindow
import platform.AppKit.NSWindowStyleMaskBorderless
import platform.Foundation.NSMakePoint
import platform.Foundation.NSMakeSize

private const val WindowWidth = 700.0
private const val DefaultWindowHeight = 900.0
private const val TrayVerticalGap = 8.0
private const val MaxWindowHeightRatio = 0.8
private const val MinimumWindowHeight = 280.0

class HandyTrayBridge {
    fun isWindowVisible(): Boolean {
        return HandyComposeWindowManager.isVisible()
    }

    fun containsWindowPoint(screenX: Double, screenY: Double): Boolean {
        return HandyComposeWindowManager.containsPoint(screenX, screenY)
    }

    fun showWindow() {
        HandyComposeWindowManager.show()
    }

    fun hideWindow() {
        HandyComposeWindowManager.hide()
    }

    fun toggleWindow() {
        HandyComposeWindowManager.toggle()
    }

    fun toggleWindow(anchorCenterX: Double, anchorMinY: Double) {
        HandyComposeWindowManager.toggle(anchorCenterX, anchorMinY)
    }
}

private object HandyComposeWindowManager {
    private var activeWindow: NSWindow? = null
    private var activeAnchor: WindowAnchor? = null

    fun show() {
        show(anchor = null)
    }

    private fun show(anchor: WindowAnchor?) {
        NSApplication.sharedApplication.activateIgnoringOtherApps(true)
        activeAnchor = anchor ?: activeAnchor

        val existingWindow = activeWindow
        if (existingWindow != null) {
            applyWindowFrame(existingWindow)
            existingWindow.makeKeyAndOrderFront(null)
            return
        }

        Window(
            title = "Handy",
            size = DpSize(WindowWidth.dp, DefaultWindowHeight.dp),
        ) {
            activeWindow = window
            configureWindow(window)
            applyWindowFrame(window)
            window.makeKeyAndOrderFront(null)
            App()
        }
    }

    fun hide() {
        activeWindow?.orderOut(null)
    }

    fun isVisible(): Boolean {
        return activeWindow?.isVisible() == true
    }

    @OptIn(ExperimentalForeignApi::class)
    fun containsPoint(screenX: Double, screenY: Double): Boolean {
        val window = activeWindow ?: return false
        if (!window.isVisible()) return false

        return window.frame.useContents {
            val minX = origin.x
            val maxX = origin.x + size.width
            val minY = origin.y
            val maxY = origin.y + size.height
            screenX in minX..maxX && screenY in minY..maxY
        }
    }

    fun toggle() {
        toggle(anchor = null)
    }

    fun toggle(anchorCenterX: Double, anchorMinY: Double) {
        toggle(anchor = WindowAnchor(anchorCenterX, anchorMinY))
    }

    private fun toggle(anchor: WindowAnchor?) {
        activeAnchor = anchor ?: activeAnchor
        val existingWindow = activeWindow
        if (existingWindow == null) {
            show(anchor)
            return
        }

        if (existingWindow.isVisible()) {
            existingWindow.orderOut(null)
        } else {
            NSApplication.sharedApplication.activateIgnoringOtherApps(true)
            applyWindowFrame(existingWindow)
            existingWindow.makeKeyAndOrderFront(null)
        }
    }

    private fun configureWindow(window: NSWindow) {
        window.styleMask = NSWindowStyleMaskBorderless
        window.title = ""
        window.backgroundColor = NSColor.windowBackgroundColor
        window.hidesOnDeactivate = false
        window.hasShadow = true
        window.movable = false
        window.setMovableByWindowBackground(false)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun applyWindowFrame(window: NSWindow) {
        val targetScreen = activeAnchor?.let(::screenForAnchor) ?: window.screen
        val targetHeight = windowHeightForScreen(targetScreen)
        window.setContentSize(NSMakeSize(WindowWidth, targetHeight))
        activeAnchor?.let { positionWindow(window, it) }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun windowHeightForScreen(
        screen: NSScreen?,
    ): Double {
        val screenHeight = screen?.visibleFrame?.useContents {
            size.height * MaxWindowHeightRatio
        } ?: DefaultWindowHeight

        return screenHeight
            .coerceAtLeast(MinimumWindowHeight)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun screenForAnchor(anchor: WindowAnchor): NSScreen? {
        return NSScreen.screens
            .filterIsInstance<NSScreen>()
            .firstOrNull { screen ->
                screen.frame.useContents {
                    anchor.centerX in origin.x..(origin.x + size.width) &&
                        anchor.minY in origin.y..(origin.y + size.height)
                }
            }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun positionWindow(window: NSWindow, anchor: WindowAnchor) {
        val targetScreen = activeAnchor?.let(::screenForAnchor) ?: window.screen
        val windowHeight = window.frame.useContents { size.height }
        val preferredTopLeftX = anchor.centerX - (WindowWidth / 2.0)
        val preferredTopLeftY = anchor.minY - TrayVerticalGap

        val (topLeftX, topLeftY) = targetScreen?.visibleFrame?.useContents {
            val minX = origin.x + TrayVerticalGap
            val maxX = origin.x + size.width - WindowWidth - TrayVerticalGap
            val minY = origin.y + windowHeight
            val maxY = origin.y + size.height

            val clampedX = if (maxX >= minX) {
                preferredTopLeftX.coerceIn(minX, maxX)
            } else {
                minX
            }
            val clampedY = if (maxY >= minY) {
                preferredTopLeftY.coerceIn(minY, maxY)
            } else {
                maxY
            }

            clampedX to clampedY
        } ?: (preferredTopLeftX to preferredTopLeftY)

        window.setFrameTopLeftPoint(NSMakePoint(topLeftX, topLeftY))
    }
}

private data class WindowAnchor(
    val centerX: Double,
    val minY: Double,
)
