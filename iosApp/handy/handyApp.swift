import AppKit
import ComposeApp
import ServiceManagement
import SwiftUI

@main
struct handyApp: App {
    @NSApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    var body: some Scene {
        Settings {
            EmptyView()
        }
    }
}

final class AppDelegate: NSObject, NSApplicationDelegate {
    private enum LaunchAtLoginPreference {
        static let didPromptKey = "didPromptLaunchAtLogin"
    }

    private var statusItem: NSStatusItem?
    private var localMouseMonitor: Any?
    private var globalMouseMonitor: Any?
    private let statusMenu = NSMenu()
    private let launchAtLoginMenuItem = NSMenuItem()
    private let trayBridge = HandyTrayBridge()

    func applicationDidFinishLaunching(_ notification: Notification) {
        NSApp.setActivationPolicy(.accessory)

        let item = NSStatusBar.system.statusItem(withLength: NSStatusItem.variableLength)
        statusMenu.autoenablesItems = false
        launchAtLoginMenuItem.target = self
        launchAtLoginMenuItem.action = #selector(toggleLaunchAtLogin)
        let quitMenuItem = NSMenuItem(title: "종료", action: #selector(terminateApp), keyEquivalent: "")
        quitMenuItem.target = self
        statusMenu.addItem(launchAtLoginMenuItem)
        statusMenu.addItem(.separator())
        statusMenu.addItem(quitMenuItem)

        if let button = item.button {
            button.image = NSImage(
                systemSymbolName: "graduationcap.fill",
                accessibilityDescription: "Handy"
            )
            button.action = #selector(handleStatusItemClick(_:))
            button.target = self
            button.sendAction(on: [.leftMouseUp, .rightMouseUp])
        }

        statusItem = item
        installClickOutsideMonitor()
        promptLaunchAtLoginIfNeeded()
    }

    @objc
    private func handleStatusItemClick(_ sender: NSStatusBarButton) {
        switch NSApp.currentEvent?.type {
        case .rightMouseUp:
            showStatusMenu()
        default:
            toggleHandyWindow()
        }
    }

    private func showStatusMenu() {
        trayBridge.hideWindow()
        refreshStatusMenu()
        statusItem?.menu = statusMenu
        statusItem?.button?.performClick(nil)
        statusItem?.menu = nil
    }

    private func toggleHandyWindow() {
        guard
            let button = statusItem?.button,
            let buttonWindow = button.window
        else {
            trayBridge.toggleWindow()
            return
        }

        let buttonFrameInWindow = button.convert(button.bounds, to: nil)
        let buttonFrameOnScreen = buttonWindow.convertToScreen(buttonFrameInWindow)

        trayBridge.toggleWindow(
            anchorCenterX: buttonFrameOnScreen.midX,
            anchorMinY: buttonFrameOnScreen.minY
        )
    }

    private func installClickOutsideMonitor() {
        let eventMask: NSEvent.EventTypeMask = [.leftMouseDown, .rightMouseDown]

        localMouseMonitor = NSEvent.addLocalMonitorForEvents(matching: eventMask) { [weak self] event in
            self?.hideWindowIfNeededForCurrentMouseLocation()
            return event
        }

        globalMouseMonitor = NSEvent.addGlobalMonitorForEvents(matching: eventMask) { [weak self] _ in
            self?.hideWindowIfNeededForCurrentMouseLocation()
        }
    }

    private func hideWindowIfNeededForCurrentMouseLocation() {
        guard trayBridge.isWindowVisible() else { return }

        let mouseLocation = NSEvent.mouseLocation
        if isMouseInsideStatusItem(mouseLocation) { return }
        if trayBridge.containsWindowPoint(screenX: mouseLocation.x, screenY: mouseLocation.y) { return }

        trayBridge.hideWindow()
    }

    private func isMouseInsideStatusItem(_ point: NSPoint) -> Bool {
        guard
            let button = statusItem?.button,
            let buttonWindow = button.window
        else {
            return false
        }

        let buttonFrameInWindow = button.convert(button.bounds, to: nil)
        let buttonFrameOnScreen = buttonWindow.convertToScreen(buttonFrameInWindow)
        return buttonFrameOnScreen.contains(point)
    }

    @objc
    private func terminateApp() {
        trayBridge.hideWindow()
        NSApp.terminate(nil)
    }

    @objc
    private func toggleLaunchAtLogin() {
        let appService = SMAppService.mainApp

        do {
            switch appService.status {
            case .enabled:
                try appService.unregister()
            case .notRegistered:
                try appService.register()
            case .requiresApproval:
                SMAppService.openSystemSettingsLoginItems()
            case .notFound:
                showLaunchAtLoginUnavailableAlert()
            @unknown default:
                showLaunchAtLoginUnavailableAlert()
            }
        } catch {
            showLaunchAtLoginFailureAlert(error: error)
        }

        refreshStatusMenu()
    }

    private func promptLaunchAtLoginIfNeeded() {
        let defaults = UserDefaults.standard
        if defaults.bool(forKey: LaunchAtLoginPreference.didPromptKey) {
            return
        }

        defaults.set(true, forKey: LaunchAtLoginPreference.didPromptKey)

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) { [weak self] in
            guard let self else { return }
            let appService = SMAppService.mainApp
            if appService.status != .notRegistered {
                return
            }

            NSApp.activate(ignoringOtherApps: true)

            let alert = NSAlert()
            alert.messageText = "맥북이 켜질 때 Handy도 함께 실행할까요?"
            alert.informativeText = "나중에 시스템 설정의 로그인 항목에서도 변경할 수 있습니다."
            alert.addButton(withTitle: "켜기")
            alert.addButton(withTitle: "나중에")

            guard alert.runModal() == .alertFirstButtonReturn else { return }
            self.enableLaunchAtLogin()
        }
    }

    private func enableLaunchAtLogin() {
        do {
            try SMAppService.mainApp.register()
        } catch {
            showLaunchAtLoginFailureAlert(error: error)
        }
    }

    private func showLaunchAtLoginFailureAlert(error: Error) {
        NSApp.activate(ignoringOtherApps: true)

        let alert = NSAlert()
        alert.messageText = "자동 실행 설정을 완료하지 못했습니다."
        alert.informativeText = "시스템 설정 > 로그인 항목에서 Handy를 직접 허용할 수 있습니다.\n\(error.localizedDescription)"
        alert.addButton(withTitle: "설정 열기")
        alert.addButton(withTitle: "닫기")

        if alert.runModal() == .alertFirstButtonReturn {
            SMAppService.openSystemSettingsLoginItems()
        }
    }

    private func refreshStatusMenu() {
        switch SMAppService.mainApp.status {
        case .enabled:
            launchAtLoginMenuItem.title = "자동 실행 끄기"
            launchAtLoginMenuItem.isEnabled = true
        case .notRegistered:
            launchAtLoginMenuItem.title = "자동 실행 켜기"
            launchAtLoginMenuItem.isEnabled = true
        case .requiresApproval:
            launchAtLoginMenuItem.title = "자동 실행 허용하기"
            launchAtLoginMenuItem.isEnabled = true
        case .notFound:
            launchAtLoginMenuItem.title = "자동 실행 사용 불가"
            launchAtLoginMenuItem.isEnabled = false
        @unknown default:
            launchAtLoginMenuItem.title = "자동 실행 설정"
            launchAtLoginMenuItem.isEnabled = false
        }
    }

    private func showLaunchAtLoginUnavailableAlert() {
        NSApp.activate(ignoringOtherApps: true)

        let alert = NSAlert()
        alert.messageText = "자동 실행을 사용할 수 없습니다."
        alert.informativeText = "현재 앱 구성에서는 로그인 항목을 찾지 못했습니다."
        alert.addButton(withTitle: "닫기")
        alert.runModal()
    }
}
