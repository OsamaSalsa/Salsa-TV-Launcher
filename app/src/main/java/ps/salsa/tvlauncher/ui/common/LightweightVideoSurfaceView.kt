package ps.salsa.tvlauncher.ui.common

import android.content.Context
import android.graphics.SurfaceTexture
import android.util.AttributeSet
import android.view.Gravity
import android.view.SurfaceView
import android.view.TextureView
import android.view.View
import android.widget.FrameLayout
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import kotlin.math.abs

/**
 * Lightweight, zero-overhead video container that replaces `androidx.media3:media3-ui`'s
 * heavy `PlayerView` (which pulls in `RecyclerView` and 150+ controller drawables/strings).
 * Supports both `SurfaceView` (primary hardware TV overlay) and `TextureView` (fallback),
 * plus `RESIZE_MODE_FIT`, `RESIZE_MODE_FILL`, and `RESIZE_MODE_ZOOM`.
 */
class LightweightVideoSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    useTextureView: Boolean = false
) : FrameLayout(context, attrs) {

    companion object {
        const val RESIZE_MODE_FIT = 0
        const val RESIZE_MODE_FILL = 3
        const val RESIZE_MODE_ZOOM = 4
    }

    val videoSurfaceView: View = if (useTextureView) {
        TextureView(context).apply {
            isOpaque = false
        }
    } else {
        SurfaceView(context)
    }

    private var videoWidth: Int = 0
    private var videoHeight: Int = 0
    private var pixelWidthHeightRatio: Float = 1f

    var resizeMode: Int = RESIZE_MODE_FIT
        set(value) {
            if (field != value) {
                field = value
                requestLayout()
            }
        }

    private val videoSizeListener = object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: VideoSize) {
            updateVideoSize(videoSize)
        }
    }

    var player: Player? = null
        set(value) {
            if (field === value) return
            val old = field
            if (old != null) {
                old.removeListener(videoSizeListener)
                try {
                    when (val sv = videoSurfaceView) {
                        is SurfaceView -> old.clearVideoSurfaceView(sv)
                        is TextureView -> old.clearVideoTextureView(sv)
                    }
                } catch (_: Exception) {}
            }
            field = value
            if (value != null) {
                value.addListener(videoSizeListener)
                try {
                    when (val sv = videoSurfaceView) {
                        is SurfaceView -> value.setVideoSurfaceView(sv)
                        is TextureView -> value.setVideoTextureView(sv)
                    }
                } catch (_: Exception) {}
                updateVideoSize(value.videoSize)
            } else {
                videoWidth = 0
                videoHeight = 0
                pixelWidthHeightRatio = 1f
                requestLayout()
            }
        }

    init {
        isFocusable = false
        isFocusableInTouchMode = false
        val lp = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
        addView(videoSurfaceView, lp)

        if (videoSurfaceView is TextureView) {
            videoSurfaceView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                    try { player?.setVideoTextureView(videoSurfaceView) } catch (_: Exception) {}
                }
                override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean = true
                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
            }
        }
    }

    private fun updateVideoSize(videoSize: VideoSize) {
        val w = videoSize.width
        val h = videoSize.height
        val ratio = if (videoSize.pixelWidthHeightRatio > 0f) videoSize.pixelWidthHeightRatio else 1f
        if (w != videoWidth || h != videoHeight || ratio != pixelWidthHeightRatio) {
            videoWidth = w
            videoHeight = h
            pixelWidthHeightRatio = ratio
            requestLayout()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val containerWidth = measuredWidth
        val containerHeight = measuredHeight
        if (containerWidth <= 0 || containerHeight <= 0) return

        var childWidth = containerWidth
        var childHeight = containerHeight

        if (resizeMode != RESIZE_MODE_FILL && videoWidth > 0 && videoHeight > 0) {
            val videoAspectRatio = (videoWidth * pixelWidthHeightRatio) / videoHeight.toFloat()
            val viewAspectRatio = containerWidth.toFloat() / containerHeight.toFloat()
            val aspectDeformation = videoAspectRatio / viewAspectRatio - 1f
            if (abs(aspectDeformation) > 0.01f) {
                when (resizeMode) {
                    RESIZE_MODE_FIT -> {
                        if (aspectDeformation > 0f) {
                            childHeight = (containerWidth / videoAspectRatio).toInt()
                        } else {
                            childWidth = (containerHeight * videoAspectRatio).toInt()
                        }
                    }
                    RESIZE_MODE_ZOOM -> {
                        if (aspectDeformation > 0f) {
                            childWidth = (containerHeight * videoAspectRatio).toInt()
                        } else {
                            childHeight = (containerWidth / videoAspectRatio).toInt()
                        }
                    }
                }
            }
        }

        val childWSpec = MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY)
        val childHSpec = MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY)
        videoSurfaceView.measure(childWSpec, childHSpec)
    }
}
