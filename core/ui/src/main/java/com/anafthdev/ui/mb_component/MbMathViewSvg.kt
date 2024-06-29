//package com.anafthdev.ui.mb_component
//
//import android.annotation.SuppressLint
//import android.view.ViewGroup
//import android.webkit.JavascriptInterface
//import android.webkit.WebView
//import android.webkit.WebViewClient
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.size
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.Stable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.toArgb
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import coil.compose.AsyncImage
//import coil.decode.SvgDecoder
//import coil.request.ImageRequest
//import com.anafthdev.ui.theme.MbTheme
//import java.net.URLEncoder
//
//
//@SuppressLint("SetJavaScriptEnabled")
//@Composable
//fun MbMathView(
//	modifier: Modifier = Modifier,
//	containerColor: Color = MbTheme.colorScheme.primaryContainer,
//	state: MbMathState = rememberMbMathState()
//) {
//	val client = remember { WebViewClient() }
//	var svg by remember { mutableStateOf<String?>(null) }
//
//	val onSVGRendered: (String) -> Unit = { svgContent ->
//		svg = svgContent
//	}
//
//	Box(
//		contentAlignment = Alignment.Center,
//		modifier = modifier
//	) {
//		AndroidView(
//			factory = { ctx ->
//				WebView(ctx).apply {
//					layoutParams = ViewGroup.LayoutParams(
//						ViewGroup.LayoutParams.MATCH_PARENT,
//						ViewGroup.LayoutParams.MATCH_PARENT
//					)
//
//					webViewClient = client
//					setBackgroundColor(containerColor.toArgb())
//
//					settings.apply {
//						javaScriptEnabled = true
//						loadWithOverviewMode = true
//						useWideViewPort = true
//						setSupportZoom(false)
//					}
//
//					addJavascriptInterface(JsInterface(onSVGRendered), "Android")
//
//					// Disable scrolling
//					isVerticalScrollBarEnabled = false
//					isHorizontalScrollBarEnabled = false
//				}
//			},
//			update = { webView ->
//				webView.loadDataWithBaseURL(
//					"file:///android_asset/",
//					buildHtml(state.formula),
//					"text/html",
//					"UTF-8",
//					null
//				)
//			},
//			modifier = Modifier
//				.matchParentSize()
//		)
//
//		svg?.let {
//			val svgUri = "data:image/svg+xml;utf8," + URLEncoder.encode(svg, "UTF-8")
//
//			AsyncImage(
//				model = ImageRequest.Builder(LocalContext.current)
//					.data(svgUri)
//					.decoderFactory(SvgDecoder.Factory())
//					.build(),
//				contentDescription = null,
//				modifier = Modifier
//					.size(24.dp)
//			)
//		}
//	}
//}
//
//@Composable
//fun rememberMbMathState(
//	initialFormula: String = "",
//	initialTextSize: String = "128px",
//	onSVGRendered: (String) -> Unit = {}
//): MbMathState {
//	return remember {
//		MbMathState(initialFormula, initialTextSize, onSVGRendered)
//	}
//}
//
///**
// * @param initialFormula The initial formula to be rendered
// * @param initialTextSize The initial text size in px of the formula
// */
//@Stable
//class MbMathState(
//	initialFormula: String,
//	initialTextSize: String,
//	val onSVGRendered: (String) -> Unit
//) {
//
//	var formula: String by mutableStateOf(initialFormula)
//		private set
//
//	var textSize: String by mutableStateOf(initialTextSize)
//		private set
//
//	fun updateFormula(formula: String) {
//		this.formula = formula
//	}
//
//	fun updateTextSize(textSize: String) {
//		this.textSize = textSize
//	}
//
//}
//
//private class JsInterface(private val callback: (String) -> Unit) {
//	@JavascriptInterface
//	fun onSVGRendered(svg: String) {
//		callback(svg)
//	}
//}
//
//
//private fun buildHtml(formula: String): String {
//	return """
//        <!DOCTYPE html>
//        <html>
//        <head>
//            <script type="text/javascript" async
//                src="file:///android_asset/math_jax/es5/tex-svg.js">
//            </script>
//
//            <style>
//                body, html {
//                    height: 100%;
//                    margin: 0;
//                    display: flex;
//                    justify-content: center;
//                    align-items: center;
//                    overflow: hidden;
//                }
//                .formula {
//                    text-align: center;
//                    visibility: hidden; /* Start as hidden */
//                }
//            </style>
//        </head>
//        <body>
//            <div class="formula" id="formula">\[ $formula \]</div>
//            <script>
//                function renderMathAsSVG() {
//                    MathJax.tex2svgPromise('\\[ $formula \\]').then(function (node) {
//                        var svg = MathJax.startup.adaptor.innerHTML(node);
//                        // Pass the SVG back to the Android interface
//                        Android.onSVGRendered(svg);
//                    }).catch(function (err) {
//                        console.error(err.message);
//                    });
//                }
//                window.onload = function() {
//                    MathJax.startup.promise.then(() => {
//                        renderMathAsSVG();
//                    });
//                };
//            </script>
//        </body>
//        </html>
//    """.trimIndent()
//}
//
//
