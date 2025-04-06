import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        HelperKtKt.doInitKoin()
    }

	var body: some Scene {
		WindowGroup {
			ContentView()
		}
	}
}
//
//import Combine
//import RadioPlayer
//
///// Bind the KMP `PlatformMediaPlayer` to the SPM `MediaPlayController`
//class MediaPlayer: PlatformMediaPlayer {
//    private let player = MediaPlayController()
//    private var progressSubscription: AnyCancellable?
//    private var stateSubscription: AnyCancellable?
//
//    // MARK: -
//
//    func playItem(mediaPlayerItem item: MediaPlayerItem) {
//        debugPrint(#function, item.url)
//        player.play(url: URL(string: item.url)!)
//    }
//
//    func pause() {
//        debugPrint(#function)
//        player.pause()
//    }
//
//    func play() {
//        debugPrint(#function)
//        player.play()
//    }
//
//    func stop() {
//        debugPrint(#function)
//        player.stop()
//    }
//
//    func seekTo(seconds: Int32) {
//        debugPrint(#function, seconds)
//    }
//
//    func skip(seconds: Int32) {
//        debugPrint(#function, seconds)
//    }
//
//    // MARK: - Subscriptions
//
//    func subscribeProgress(callback: @escaping (KotlinPair<KotlinDouble, KotlinDouble>) -> Void) {
//        progressSubscription = player.playProgress
//            .map {
//                KotlinPair<KotlinDouble, KotlinDouble>(
//                    first: KotlinDouble(value: $0.progress),
//                    second: KotlinDouble(value: $0.duration)
//                )
//            }
//            .sink(receiveValue: callback)
//    }
//
//    func subscribeState(callback: @escaping (PlaybackState) -> Void) {
//        stateSubscription = player.state
//            .map {
//                switch $0 {
//                case .stopped:
//                    return PlaybackState.stopped
//                case .playing:
//                    return PlaybackState.playing
//                case .paused:
//                    return PlaybackState.paused
//                case .buffering:
//                    return PlaybackState.buffering
//                }
//            }
//            .sink(receiveValue: callback)
//    }
//
//}
